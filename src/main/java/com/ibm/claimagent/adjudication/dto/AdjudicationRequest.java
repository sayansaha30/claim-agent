package com.ibm.claimagent.adjudication.dto;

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
@Schema(description = "Request containing all evidence needed for final adjudication decision")
public class AdjudicationRequest {

    @NotBlank
    @Schema(description = "Claim ID", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @NotBlank
    @Schema(description = "Policy ID", example = "POL-001")
    private String policyId;

    @Schema(description = "Whether the incident is covered under the policy", example = "true")
    private boolean covered;

    @NotBlank
    @Schema(description = "Fraud risk level from fraud service", example = "LOW", allowableValues = {"LOW", "MEDIUM", "HIGH"})
    private String fraudRiskLevel;

    @NotBlank
    @Schema(description = "Damage severity from damage assessment", example = "MODERATE",
            allowableValues = {"MINOR", "MODERATE", "SEVERE", "TOTAL_LOSS"})
    private String severity;

    @Schema(description = "Total repair estimate from estimation service in USD", example = "5635.00")
    private double totalEstimate;

    @Schema(description = "Policy coverage limit in USD", example = "50000.00")
    private double limits;

    @Schema(description = "Policy deductible amount in USD", example = "500.00")
    private double deductible;
}
