package com.failsafeai.entity;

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
@Table(name = "documents", indexes = {
    @Index(name = "idx_documents_application", columnList = "application_id"),
    @Index(name = "idx_documents_verification", columnList = "verification_status")
})
public class DocumentEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @Column(name = "document_type", nullable = false, length = 80)
    private String documentType;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(name = "storage_reference", nullable = false, length = 1024)
    private String storageReference;

    @Column(nullable = false)
    private boolean required;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 24)
    private DocumentVerificationStatus verificationStatus = DocumentVerificationStatus.PENDING;

    protected DocumentEntity() {
    }

    public DocumentEntity(ApplicationEntity application, String documentType, String fileName,
            String contentType, String storageReference, boolean required) {
        this.application = application;
        this.documentType = documentType;
        this.fileName = fileName;
        this.contentType = contentType;
        this.storageReference = storageReference;
        this.required = required;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public String getDocumentType() {
        return documentType;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public String getStorageReference() {
        return storageReference;
    }

    public boolean isRequired() {
        return required;
    }

    public DocumentVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void updateVerificationStatus(DocumentVerificationStatus status) {
        this.verificationStatus = status;
    }
}
