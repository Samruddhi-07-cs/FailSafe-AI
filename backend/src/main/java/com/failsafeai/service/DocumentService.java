package com.failsafeai.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.failsafeai.dto.CreateDocumentRequest;
import com.failsafeai.dto.DocumentResponse;
import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.DocumentEntity;
import com.failsafeai.entity.DocumentVerificationStatus;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.entity.UserRole;
import com.failsafeai.exception.ResourceNotFoundException;
import com.failsafeai.repository.DocumentRepository;

@Service
@Transactional(readOnly = true)
public class DocumentService {

    private final DocumentRepository documents;
    private final ApplicationService applications;
    private final UserService users;

    public DocumentService(DocumentRepository documents, ApplicationService applications, UserService users) {
        this.documents = documents;
        this.applications = applications;
        this.users = users;
    }

    @Transactional
    public DocumentResponse create(String email, Long applicationId, CreateDocumentRequest request) {
        ApplicationEntity application = applications.requireReadable(email, applicationId);
        if (!application.getOwner().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Only the application owner can add documents");
        }
        DocumentEntity document = documents.save(new DocumentEntity(application, request.documentType().trim(),
                request.fileName().trim(), request.contentType(), request.storageReference().trim(), request.required()));
        return toResponse(document);
    }

    public List<DocumentResponse> list(String email, Long applicationId) {
        applications.requireReadable(email, applicationId);
        return documents.findAllByApplicationIdOrderByCreatedAtDesc(applicationId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public DocumentResponse updateVerification(String email, Long documentId, DocumentVerificationStatus status) {
        UserEntity user = users.requireByEmail(email);
        if (user.getRole() != UserRole.OFFICER) {
            throw new AccessDeniedException("Only officers can verify documents");
        }
        DocumentEntity document = documents.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));
        document.updateVerificationStatus(status);
        return toResponse(document);
    }

    private DocumentResponse toResponse(DocumentEntity document) {
        return new DocumentResponse(document.getId(), document.getApplication().getId(),
                document.getDocumentType(), document.getFileName(), document.getContentType(),
                document.isRequired(), document.getVerificationStatus(), document.getCreatedAt(),
                document.getUpdatedAt());
    }
}
