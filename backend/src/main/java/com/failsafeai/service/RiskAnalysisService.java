package com.failsafeai.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.failsafeai.dto.FailureChainResponse;
import com.failsafeai.dto.RecommendationResponse;
import com.failsafeai.dto.RiskAssessmentResponse;
import com.failsafeai.dto.SimulationRequest;
import com.failsafeai.dto.SimulationResponse;
import com.failsafeai.engine.FailureChainAnalyzer;
import com.failsafeai.engine.RiskEngine;
import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.DocumentVerificationStatus;
import com.failsafeai.entity.RecommendationEntity;
import com.failsafeai.entity.RiskAssessmentEntity;
import com.failsafeai.entity.SimulationEntity;
import com.failsafeai.entity.TaskDependencyEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.repository.DocumentRepository;
import com.failsafeai.repository.RecommendationRepository;
import com.failsafeai.repository.RiskAssessmentRepository;
import com.failsafeai.repository.SimulationRepository;
import com.failsafeai.repository.TaskDependencyRepository;
import com.failsafeai.repository.TaskRepository;

@Service
@Transactional(readOnly = true)
public class RiskAnalysisService {

    private final ApplicationService applications;
    private final TaskRepository tasks;
    private final DocumentRepository documents;
    private final TaskDependencyRepository dependencies;
    private final RiskAssessmentRepository assessments;
    private final RecommendationRepository recommendations;
    private final SimulationRepository simulations;
    private final RiskEngine riskEngine;
    private final FailureChainAnalyzer chainAnalyzer;

    public RiskAnalysisService(ApplicationService applications, TaskRepository tasks,
            DocumentRepository documents, TaskDependencyRepository dependencies,
            RiskAssessmentRepository assessments, RecommendationRepository recommendations,
            SimulationRepository simulations, RiskEngine riskEngine,
            FailureChainAnalyzer chainAnalyzer) {
        this.applications = applications;
        this.tasks = tasks;
        this.documents = documents;
        this.dependencies = dependencies;
        this.assessments = assessments;
        this.recommendations = recommendations;
        this.simulations = simulations;
        this.riskEngine = riskEngine;
        this.chainAnalyzer = chainAnalyzer;
    }

    @Transactional
    public RiskAssessmentResponse calculateRisk(String email, Long applicationId) {
        ApplicationEntity application = applications.requireReadable(email, applicationId);
        List<TaskEntity> taskList = tasks.findAllByApplicationIdOrderByDueDateAsc(applicationId);
        var documentList = documents.findAllByApplicationIdOrderByCreatedAtDesc(applicationId);
        var dependencyList = dependencies.findAllByDependentTask_Application_Id(applicationId);
        RiskEngine.Result result = riskEngine.calculate(application, taskList, documentList,
                dependencyList, 0);
        RiskAssessmentEntity assessment = assessments.save(new RiskAssessmentEntity(application,
                result.score(), result.classification(), result.deadlineRisk(), result.missingDocumentRisk(),
                result.dependencyRisk(), result.verificationDelayRisk()));
        return new RiskAssessmentResponse(applicationId, assessment.getScore(), assessment.getClassification(),
                assessment.getDeadlineRisk(), assessment.getMissingDocumentRisk(), assessment.getDependencyRisk(),
                assessment.getVerificationDelayRisk(), result.factors(), assessment.getCreatedAt());
    }

    public FailureChainResponse failureChain(String email, Long applicationId) {
        applications.requireReadable(email, applicationId);
        List<TaskEntity> taskList = tasks.findAllByApplicationIdOrderByDueDateAsc(applicationId);
        List<TaskDependencyEntity> dependencyList = dependencies
                .findAllByDependentTask_Application_Id(applicationId);
        return chainAnalyzer.analyze(taskList, dependencyList);
    }

    @Transactional
    public List<RecommendationResponse> recommendations(String email, Long applicationId) {
        ApplicationEntity application = applications.requireReadable(email, applicationId);
        RiskAssessmentResponse risk = calculateRisk(email, applicationId);
        List<TaskEntity> taskList = tasks.findAllByApplicationIdOrderByDueDateAsc(applicationId);
        var documentList = documents.findAllByApplicationIdOrderByCreatedAtDesc(applicationId);

        recommendations.deleteAllByApplication_Id(applicationId);
        List<RecommendationEntity> generated = new ArrayList<>();
        if (risk.missingDocumentRisk() >= 50) {
            long missing = documentList.stream()
                    .filter(document -> document.isRequired()
                            && document.getVerificationStatus() != DocumentVerificationStatus.VERIFIED)
                    .count();
            generated.add(new RecommendationEntity(application, "HIGH",
                    missing > 0 ? "Verify or submit missing required documents" : "Upload required documents",
                    "Required documents are unresolved. Missing or mismatch information can delay review and downstream approvals."));
        }
        if (!taskList.isEmpty() && taskList.stream().anyMatch(task -> task.getStatus().name().equals("BLOCKED")
                || task.getStatus().name().equals("PENDING"))) {
            generated.add(new RecommendationEntity(application, "HIGH",
                    "Unblock the earliest pending workflow task",
                    "Pending and blocked tasks hold downstream work. Completing the earliest prerequisite reduces cascading delay."));
        }
        if (risk.verificationDelayRisk() >= 50) {
            generated.add(new RecommendationEntity(application, "MEDIUM",
                    "Follow up on verification",
                    "Pending verification extends the projected review date and increases the chance of approval delay."));
        }
        if (risk.deadlineRisk() >= 50) {
            generated.add(new RecommendationEntity(application, "HIGH",
                    "Advance deadline-critical actions",
                    "The deadline is close relative to remaining work. Prioritize actions that affect the longest task chain."));
        }
        if (generated.isEmpty()) {
            generated.add(new RecommendationEntity(application, "LOW", "Maintain current progress",
                    "No dominant heuristic warning is active. Continue monitoring the deadline and verification status."));
        }

        recommendations.saveAll(generated);
        return recommendations.findAllByApplication_IdAndResolvedFalseOrderByCreatedAtDesc(applicationId)
                .stream().map(item -> new RecommendationResponse(item.getId(), item.getPriority(),
                        item.getTitle(), item.getExplanation(), item.getCreatedAt())).toList();
    }

    @Transactional
    public SimulationResponse simulate(String email, Long applicationId, SimulationRequest request) {
        ApplicationEntity application = applications.requireReadable(email, applicationId);
        RiskAssessmentResponse baseline = calculateRisk(email, applicationId);
        List<TaskEntity> taskList = tasks.findAllByApplicationIdOrderByDueDateAsc(applicationId);

        long baselineDuration = Math.max(taskList.size() * 3L, 3L);
        long projectedDuration = 0;
        for (TaskEntity task : taskList) {
            Integer override = request.taskDurationDays().get(task.getId());
            projectedDuration += override == null ? 3L : override;
        }
        if (projectedDuration == 0) {
            projectedDuration = 3;
        }

        LocalDate baselineCompletion = LocalDate.now().plusDays(baselineDuration + request.verificationDelayDays());
        LocalDate projectedCompletion = LocalDate.now().plusDays(projectedDuration + request.verificationDelayDays());

        var documentList = documents.findAllByApplicationIdOrderByCreatedAtDesc(applicationId);
        var dependencyList = dependencies.findAllByDependentTask_Application_Id(applicationId);
        RiskEngine.Result projected = riskEngine.calculate(application, taskList, documentList,
                dependencyList, request.verificationDelayDays());

        SimulationEntity simulation = simulations.save(new SimulationEntity(application, baseline.score(),
                projected.score(), baselineCompletion, projectedCompletion, request.verificationDelayDays(),
                request.taskDurationDays().size()));
        return new SimulationResponse(simulation.getBaselineScore(), simulation.getProjectedScore(),
                simulation.getProjectedScore() - simulation.getBaselineScore(),
                simulation.getBaselineCompletion(), simulation.getProjectedCompletion(),
                simulation.getVerificationDelayDays(), simulation.getTaskDurationOverrideCount());
    }
}
