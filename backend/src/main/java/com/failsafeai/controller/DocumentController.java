package com.failsafeai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.failsafeai.dto.CreateDocumentRequest;
import com.failsafeai.dto.DocumentResponse;
import com.failsafeai.dto.UpdateDocumentVerificationRequest;
import com.failsafeai.service.DocumentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class DocumentController {

    private final DocumentService documents;

    public DocumentController(DocumentService documents) {
        this.documents = documents;
    }

    @PostMapping("/applications/{applicationId}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse create(Authentication authentication, @PathVariable Long applicationId,
            @Valid @RequestBody CreateDocumentRequest request) {
        return documents.create(authentication.getName(), applicationId, request);
    }

    @GetMapping("/applications/{applicationId}/documents")
    public List<DocumentResponse> list(Authentication authentication, @PathVariable Long applicationId) {
        return documents.list(authentication.getName(), applicationId);
    }

    @PatchMapping("/documents/{documentId}/verification")
    public DocumentResponse updateVerification(Authentication authentication, @PathVariable Long documentId,
            @Valid @RequestBody UpdateDocumentVerificationRequest request) {
        return documents.updateVerification(authentication.getName(), documentId, request.status());
    }
}
