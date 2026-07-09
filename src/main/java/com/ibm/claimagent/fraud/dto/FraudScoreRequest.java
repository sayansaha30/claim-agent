package com.ibm.claimagent.fraud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to compute a fraud risk score for a claim")
public class FraudScoreRequest {

    @NotBlank
    @Schema(description = "Claim ID to score", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @NotBlank
    @Schema(description = "Customer ID", example = "CUST-001")
    private String customerId;

    @NotBlank
    @Schema(description = "Type of incident", example = "COLLISION")
    private String incidentType;

    @Positive
    @Schema(description = "Claimed amount in USD", example = "12500.00")
    private double claimedAmount;

    @NotBlank
    @Schema(description = "Incident date (ISO-8601)", example = "2025-01-15")
    private String incidentDate;
}
