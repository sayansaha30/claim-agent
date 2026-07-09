package com.ibm.claimagent.policy.dto;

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
@Schema(description = "Request to check if a specific incident type is covered under a policy")
public class CoverageCheckRequest {

    @NotBlank
    @Schema(description = "Type of incident to check coverage for", example = "COLLISION")
    private String incidentType;

    @Positive
    @Schema(description = "Estimated claim amount in USD", example = "8500.00")
    private double estimatedAmount;
}
