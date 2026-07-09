package com.ibm.claimagent.estimation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to calculate a detailed repair cost estimate")
public class EstimateRequest {

    @NotBlank
    @Schema(description = "Claim ID for correlation", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @NotBlank
    @Schema(description = "Damage severity from damage assessment", example = "MODERATE",
            allowableValues = {"MINOR", "MODERATE", "SEVERE", "TOTAL_LOSS"})
    private String severity;

    @Schema(description = "List of affected vehicle parts", example = "[\"FRONT_BUMPER\", \"HOOD\"]")
    private List<String> affectedParts;

    @Schema(description = "Year of the vehicle", example = "2022")
    private int vehicleYear;

    @Schema(description = "Vehicle make", example = "Toyota")
    private String vehicleMake;

    @Schema(description = "Vehicle model", example = "Camry")
    private String vehicleModel;

    @Schema(description = "Geographic region for cost adjustment", example = "NORTHEAST",
            allowableValues = {"NORTHEAST", "SOUTHEAST", "MIDWEST", "WEST"})
    private String region;
}
