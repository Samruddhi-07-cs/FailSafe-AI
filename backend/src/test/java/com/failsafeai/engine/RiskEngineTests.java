package com.failsafeai.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.ApplicationType;
import com.failsafeai.entity.DocumentEntity;
import com.failsafeai.entity.DocumentVerificationStatus;
import com.failsafeai.entity.TaskDependencyEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.entity.TaskStatus;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.entity.UserRole;

class RiskEngineTests {

    private final RiskEngine engine = new RiskEngine();

    @Test
    void fiveDayDeadlineAndMissingRequiredDocumentsProduceCriticalRisk() {
        UserEntity owner = new UserEntity("Demo", "demo@example.com", "hash", UserRole.STUDENT);
        ApplicationEntity application = new ApplicationEntity(owner, ApplicationType.SCHOLARSHIP,
                "Synthetic Scholarship", LocalDate.now().plusDays(5));
        TaskEntity task = new TaskEntity(application, "Upload certificate", null, null);
        task.updateStatus(TaskStatus.BLOCKED);
        DocumentEntity mismatch = new DocumentEntity(application, "BANK_DETAILS", "bank.pdf",
                "application/pdf", "private://bank.pdf", true);
        mismatch.updateVerificationStatus(DocumentVerificationStatus.MISMATCH);

        RiskEngine.Result result = engine.calculate(application, List.of(task),
                List.of(mismatch), List.<TaskDependencyEntity>of(), 0);

        assertEquals(75, result.deadlineRisk());
        assertEquals(100, result.missingDocumentRisk());
        assertEquals(100, result.dependencyRisk());
        assertEquals(100, result.verificationDelayRisk());
        assertEquals(93, result.score());
        assertEquals(com.failsafeai.entity.RiskClassification.CRITICAL, result.classification());
    }

    @Test
    void completeApplicationHasLowRisk() {
        UserEntity owner = new UserEntity("Complete", "complete@example.com", "hash", UserRole.STUDENT);
        ApplicationEntity application = new ApplicationEntity(owner, ApplicationType.ADMISSION,
                "Admission", LocalDate.now().plusDays(45));
        TaskEntity task = new TaskEntity(application, "Submit", null, null);
        task.updateStatus(TaskStatus.COMPLETED);
        DocumentEntity verified = new DocumentEntity(application, "TRANSCRIPT", "transcript.pdf",
                "application/pdf", "private://transcript.pdf", true);
        verified.updateVerificationStatus(DocumentVerificationStatus.VERIFIED);

        RiskEngine.Result result = engine.calculate(application, List.of(task),
                List.of(verified), List.<TaskDependencyEntity>of(), 0);

        assertEquals(3, result.score());
    }
}
