package com.ibm.claimagent.policy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Result of a coverage check for a specific incident type and estimated amount")
public class CoverageCheckResponse {

    @Schema(description = "Whether the incident type is covered under this policy", example = "true")
    private boolean covered;

    @Schema(description = "Deductible amount the insured must pay", example = "500.00")
    private double deductible;

    @Schema(description = "Amount the policy will cover after deductible", example = "8000.00")
    private double coveredAmount;

    @Schema(description = "Explanation of the coverage decision", example = "COLLISION is covered under this policy up to $50,000")
    private String reason;
}
