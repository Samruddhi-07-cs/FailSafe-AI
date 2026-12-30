package com.failsafeai.config;

import java.time.LocalDate;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.ApplicationStatus;
import com.failsafeai.entity.ApplicationType;
import com.failsafeai.entity.DocumentEntity;
import com.failsafeai.entity.DocumentVerificationStatus;
import com.failsafeai.entity.TaskDependencyEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.entity.TaskStatus;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.entity.UserRole;
import com.failsafeai.repository.ApplicationRepository;
import com.failsafeai.repository.DocumentRepository;
import com.failsafeai.repository.TaskDependencyRepository;
import com.failsafeai.repository.TaskRepository;
import com.failsafeai.repository.UserRepository;

@Component
@Profile("local")
public class SyntheticDemoData implements ApplicationRunner {

    private final UserRepository users;
    private final ApplicationRepository applications;
    private final TaskRepository tasks;
    private final DocumentRepository documents;
    private final TaskDependencyRepository dependencies;
    private final PasswordEncoder passwordEncoder;

    public SyntheticDemoData(UserRepository users, ApplicationRepository applications,
            TaskRepository tasks, DocumentRepository documents,
            TaskDependencyRepository dependencies, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.applications = applications;
        this.tasks = tasks;
        this.documents = documents;
        this.dependencies = dependencies;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByEmailIgnoreCase("demo.student@failsafe.local")) {
            return;
        }

        UserEntity demo = users.save(new UserEntity("Synthetic Demo Student",
                "demo.student@failsafe.local", passwordEncoder.encode("FailSafe-Demo-2026!"), UserRole.STUDENT));
        ApplicationEntity application = applications.save(new ApplicationEntity(demo,
                ApplicationType.SCHOLARSHIP, "Synthetic: National Merit Scholarship",
                LocalDate.now().plusDays(5)));
        application.updateStatus(ApplicationStatus.UNDER_REVIEW);

        TaskEntity academic = tasks.save(new TaskEntity(application, "Academic details",
                "Synthetic: academic information is complete", null));
        academic.updateStatus(TaskStatus.COMPLETED);
        TaskEntity income = tasks.save(new TaskEntity(application, "Upload income certificate",
                "Synthetic: income certificate is missing", LocalDate.now().plusDays(2)));
        TaskEntity bank = tasks.save(new TaskEntity(application, "Resolve bank details mismatch",
                "Synthetic: account name requires verification", LocalDate.now().plusDays(3)));
        bank.updateStatus(TaskStatus.BLOCKED);
        TaskEntity institute = tasks.save(new TaskEntity(application, "Institute verification",
                "Synthetic: approval is pending", LocalDate.now().plusDays(4)));

        dependencies.save(new TaskDependencyEntity(academic, income));
        dependencies.save(new TaskDependencyEntity(income, institute));
        dependencies.save(new TaskDependencyEntity(bank, institute));

        documents.save(new DocumentEntity(application, "BANK_DETAILS",
                "synthetic-bank-details.pdf", "application/pdf",
                "private://synthetic/bank-details.pdf", true));
        DocumentEntity bankDocument = documents.findAllByApplicationIdOrderByCreatedAtDesc(application.getId()).stream()
                .filter(document -> document.getDocumentType().equals("BANK_DETAILS")).findFirst().orElse(null);
        if (bankDocument != null) {
            bankDocument.updateVerificationStatus(DocumentVerificationStatus.MISMATCH);
        }

        DocumentEntity instituteDocument = documents.save(new DocumentEntity(application,
                "INSTITUTE_VERIFICATION", "synthetic-institute-verification.pdf", "application/pdf",
                "private://synthetic/institute-verification.pdf", true));
        instituteDocument.updateVerificationStatus(DocumentVerificationStatus.PENDING);
    }
}
