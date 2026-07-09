package com.ibm.claimagent.claims.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Confirmation that a document has been received and attached to the claim")
public class DocumentResponse {

    @Schema(description = "Unique document identifier", example = "DOC-A1B2C3D4")
    private String documentId;

    @Schema(description = "Claim this document is attached to")
    private String claimId;

    @Schema(description = "Type of document", example = "POLICE_REPORT")
    private String documentType;

    @Schema(description = "URL to the document file")
    private String fileUrl;

    @Schema(description = "Document description")
    private String description;

    @Schema(description = "Document processing status", example = "RECEIVED")
    private String status;

    @Schema(description = "Upload timestamp (ISO-8601)")
    private String uploadedAt;
}
