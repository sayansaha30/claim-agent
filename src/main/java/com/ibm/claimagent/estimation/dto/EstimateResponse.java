package com.ibm.claimagent.estimation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detailed repair cost estimate for a claim")
public class EstimateResponse {

    @Schema(description = "Claim ID for correlation", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Unique estimate identifier", example = "EST-A1B2C3D4")
    private String estimateId;

    @Schema(description = "Base parts cost in USD", example = "2500.00")
    private double partsCost;

    @Schema(description = "Labor cost in USD", example = "2400.00")
    private double laborCost;

    @Schema(description = "Regional adjustment multiplier applied", example = "1.15")
    private double regionalAdjustmentFactor;

    @Schema(description = "Total repair estimate in USD after all adjustments", example = "5635.00")
    private double totalEstimate;

    @Schema(description = "Currency code", example = "USD")
    private String currency;
}
