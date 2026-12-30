package com.failsafeai.engine;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.DocumentEntity;
import com.failsafeai.entity.DocumentVerificationStatus;
import com.failsafeai.entity.RiskClassification;
import com.failsafeai.entity.TaskDependencyEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.entity.TaskStatus;

@Component
public class RiskEngine {

    public Result calculate(ApplicationEntity application, List<TaskEntity> tasks,
            List<DocumentEntity> documents, List<TaskDependencyEntity> dependencies,
            int verificationDelayDays) {
        int deadlineRisk = deadlineRisk(application.getDeadline(), verificationDelayDays);
        int missingDocumentRisk = missingDocumentRisk(documents);
        int dependencyRisk = dependencyRisk(tasks, dependencies);
        int verificationDelayRisk = verificationDelayRisk(documents, verificationDelayDays);

        int score = (int) Math.round((0.30 * deadlineRisk) + (0.25 * missingDocumentRisk)
                + (0.25 * dependencyRisk) + (0.20 * verificationDelayRisk));
        score = Math.max(0, Math.min(100, score));

        List<String> factors = new ArrayList<>();
        if (deadlineRisk >= 50) {
            factors.add("Deadline risk contributes " + deadlineRisk + " points.");
        }
        if (missingDocumentRisk >= 50) {
            factors.add("Missing or incomplete documents contribute " + missingDocumentRisk + " points.");
        }
        if (dependencyRisk >= 50) {
            factors.add("Task dependencies contribute " + dependencyRisk + " points.");
        }
        if (verificationDelayRisk >= 50) {
            factors.add("Verification delay contributes " + verificationDelayRisk + " points.");
        }
        if (factors.isEmpty()) {
            factors.add("No dominant warning factor is present.");
        }

        return new Result(score, classify(score), deadlineRisk, missingDocumentRisk,
                dependencyRisk, verificationDelayRisk, factors);
    }

    public int deadlineRisk(LocalDate deadline, int verificationDelayDays) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), deadline.minusDays(verificationDelayDays));
        if (days <= 0) {
            return 100;
        }
        if (days <= 3) {
            return 90;
        }
        if (days <= 7) {
            return 75;
        }
        if (days <= 14) {
            return 50;
        }
        if (days <= 30) {
            return 25;
        }
        return 10;
    }

    public int missingDocumentRisk(List<DocumentEntity> documents) {
        List<DocumentEntity> required = documents.stream().filter(DocumentEntity::isRequired).toList();
        if (required.isEmpty()) {
            return documents.isEmpty() ? 100 : 0;
        }
        long unresolved = required.stream()
                .filter(document -> document.getVerificationStatus() != DocumentVerificationStatus.VERIFIED)
                .count();
        return (int) Math.round((unresolved * 100.0) / required.size());
    }

    public int dependencyRisk(List<TaskEntity> tasks, List<TaskDependencyEntity> dependencies) {
        if (tasks.isEmpty()) {
            return 0;
        }
        long blocked = tasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.BLOCKED)
                .count();
        if (blocked > 0) {
            return 100;
        }
        long incomplete = tasks.stream()
                .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
                .count();
        int incompleteRisk = (int) Math.round((incomplete * 100.0) / tasks.size());
        if (!dependencies.isEmpty() && incompleteRisk > 0) {
            return Math.min(100, incompleteRisk + 15);
        }
        return incompleteRisk;
    }

    public int verificationDelayRisk(List<DocumentEntity> documents, int verificationDelayDays) {
        if (documents.isEmpty()) {
            return verificationDelayDays > 0 ? 100 : 50;
        }
        long delayed = documents.stream()
                .filter(document -> document.getVerificationStatus() != DocumentVerificationStatus.VERIFIED)
                .count();
        int proportion = (int) Math.round((delayed * 100.0) / documents.size());
        if (verificationDelayDays > 0) {
            return Math.min(100, proportion + Math.min(verificationDelayDays * 5, 40));
        }
        return proportion;
    }

    public RiskClassification classify(int score) {
        if (score >= 80) {
            return RiskClassification.CRITICAL;
        }
        if (score >= 60) {
            return RiskClassification.HIGH;
        }
        if (score >= 30) {
            return RiskClassification.MEDIUM;
        }
        return RiskClassification.LOW;
    }

    public record Result(int score, RiskClassification classification, int deadlineRisk,
            int missingDocumentRisk, int dependencyRisk, int verificationDelayRisk, List<String> factors) {

    }
}
