package com.failsafeai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "recommendations")
public class RecommendationEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @Column(nullable = false, length = 80)
    private String priority;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 2000)
    private String explanation;

    @Column(nullable = false)
    private boolean resolved;

    protected RecommendationEntity() {
    }

    public RecommendationEntity(ApplicationEntity application, String priority, String title,
            String explanation) {
        this.application = application;
        this.priority = priority;
        this.title = title;
        this.explanation = explanation;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public String getPriority() {
        return priority;
    }

    public String getTitle() {
        return title;
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isResolved() {
        return resolved;
    }
}
