package com.failsafeai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateDocumentRequest(
        @NotBlank
        @Size(max = 80)
        String documentType,
        @NotBlank
        @Size(max = 255)
        String fileName,
        @NotBlank
        @Pattern(regexp = "application/pdf|image/(jpeg|png|tiff)")
        @Size(max = 120)
        String contentType,
        @NotBlank
        @Size(max = 1024)
        String storageReference,
        boolean required) {

}
