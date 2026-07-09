package com.ibm.claimagent.claims.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Full claim record including status and attached documents")
public class ClaimResponse {

    @Schema(description = "Unique claim identifier", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Policy ID under which the claim was filed", example = "POL-001")
    private String policyId;

    @Schema(description = "Customer ID of the insured", example = "CUST-001")
    private String customerId;

    @Schema(description = "Type of incident", example = "COLLISION")
    private String incidentType;

    @Schema(description = "Date of the loss (ISO-8601)", example = "2025-01-15")
    private String lossDate;

    @Schema(description = "Incident description")
    private String description;

    @Schema(description = "Location where the loss occurred")
    private String lossLocation;

    @Schema(description = "Current claim status", example = "SUBMITTED", allowableValues = {"SUBMITTED", "UNDER_REVIEW", "APPROVED", "REJECTED"})
    private String status;

    @Schema(description = "Claim creation timestamp (ISO-8601)")
    private String createdAt;

    @Schema(description = "List of documents attached to this claim")
    private List<DocumentResponse> documents;

    @Schema(description = "URLs of damage photos submitted with the claim")
    private List<String> damagePhotos;
}
