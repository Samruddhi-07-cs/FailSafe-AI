package com.failsafeai.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "applications", indexes = {
    @Index(name = "idx_applications_owner", columnList = "owner_id"),
    @Index(name = "idx_applications_deadline", columnList = "deadline")
})
public class ApplicationEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserEntity owner;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_type", nullable = false, length = 24)
    private ApplicationType type;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false)
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    protected ApplicationEntity() {
    }

    public ApplicationEntity(UserEntity owner, ApplicationType type, String title, LocalDate deadline) {
        this.owner = owner;
        this.type = type;
        this.title = title;
        this.deadline = deadline;
    }

    public UserEntity getOwner() {
        return owner;
    }

    public ApplicationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void update(String title, LocalDate deadline) {
        this.title = title;
        this.deadline = deadline;
    }

    public void updateStatus(ApplicationStatus status) {
        this.status = status;
    }
}
