package com.failsafeai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "risk_assessments")
public class RiskAssessmentEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @Column(nullable = false)
    private int score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RiskClassification classification;

    @Column(name = "deadline_risk", nullable = false)
    private int deadlineRisk;

    @Column(name = "missing_document_risk", nullable = false)
    private int missingDocumentRisk;

    @Column(name = "dependency_risk", nullable = false)
    private int dependencyRisk;

    @Column(name = "verification_delay_risk", nullable = false)
    private int verificationDelayRisk;

    protected RiskAssessmentEntity() {
    }

    public RiskAssessmentEntity(ApplicationEntity application, int score, RiskClassification classification,
            int deadlineRisk, int missingDocumentRisk, int dependencyRisk, int verificationDelayRisk) {
        this.application = application;
        this.score = score;
        this.classification = classification;
        this.deadlineRisk = deadlineRisk;
        this.missingDocumentRisk = missingDocumentRisk;
        this.dependencyRisk = dependencyRisk;
        this.verificationDelayRisk = verificationDelayRisk;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public int getScore() {
        return score;
    }

    public RiskClassification getClassification() {
        return classification;
    }

    public int getDeadlineRisk() {
        return deadlineRisk;
    }

    public int getMissingDocumentRisk() {
        return missingDocumentRisk;
    }

    public int getDependencyRisk() {
        return dependencyRisk;
    }

    public int getVerificationDelayRisk() {
        return verificationDelayRisk;
    }
}
