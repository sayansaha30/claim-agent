package com.ibm.claimagent.fraud.dto;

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
@Schema(description = "Fraud risk assessment result for a claim")
public class FraudScoreResponse {

    @Schema(description = "Claim ID that was scored", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Fraud risk score from 0.0 (no risk) to 1.0 (certain fraud)", example = "0.35")
    private double score;

    @Schema(description = "Risk level classification", example = "MEDIUM", allowableValues = {"LOW", "MEDIUM", "HIGH"})
    private String riskLevel;

    @Schema(description = "Specific fraud indicators detected", example = "[\"HIGH_CLAIM_AMOUNT\"]")
    private List<String> reasons;

    @Schema(description = "Recommended action for the agent", example = "Proceed with standard review")
    private String recommendation;
}
