package com.ibm.claimagent.claims.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to attach a supporting document to a claim")
public class DocumentRequest {

    @NotBlank
    @Schema(description = "Type of document", example = "POLICE_REPORT", allowableValues = {"POLICE_REPORT", "PHOTO", "REPAIR_ESTIMATE", "MEDICAL_REPORT", "OTHER"})
    private String documentType;

    @Schema(description = "Publicly accessible URL to the document file", example = "https://storage.example.com/docs/report-001.pdf")
    private String fileUrl;

    @Schema(description = "Brief description of the document content", example = "Police report from incident on 2025-01-15")
    private String description;
}
