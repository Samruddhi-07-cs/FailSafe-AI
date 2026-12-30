package com.failsafeai.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "simulations")
public class SimulationEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @Column(name = "baseline_score", nullable = false)
    private int baselineScore;

    @Column(name = "projected_score", nullable = false)
    private int projectedScore;

    @Column(name = "baseline_completion")
    private LocalDate baselineCompletion;

    @Column(name = "projected_completion")
    private LocalDate projectedCompletion;

    @Column(name = "verification_delay_days", nullable = false)
    private int verificationDelayDays;

    @Column(name = "task_duration_override_count", nullable = false)
    private int taskDurationOverrideCount;

    protected SimulationEntity() {
    }

    public SimulationEntity(ApplicationEntity application, int baselineScore, int projectedScore,
            LocalDate baselineCompletion, LocalDate projectedCompletion, int verificationDelayDays,
            int taskDurationOverrideCount) {
        this.application = application;
        this.baselineScore = baselineScore;
        this.projectedScore = projectedScore;
        this.baselineCompletion = baselineCompletion;
        this.projectedCompletion = projectedCompletion;
        this.verificationDelayDays = verificationDelayDays;
        this.taskDurationOverrideCount = taskDurationOverrideCount;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public int getBaselineScore() {
        return baselineScore;
    }

    public int getProjectedScore() {
        return projectedScore;
    }

    public LocalDate getBaselineCompletion() {
        return baselineCompletion;
    }

    public LocalDate getProjectedCompletion() {
        return projectedCompletion;
    }

    public int getVerificationDelayDays() {
        return verificationDelayDays;
    }

    public int getTaskDurationOverrideCount() {
        return taskDurationOverrideCount;
    }
}
