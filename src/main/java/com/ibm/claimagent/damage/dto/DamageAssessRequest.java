package com.ibm.claimagent.damage.dto;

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
@Schema(description = "Request to assess vehicle damage")
public class DamageAssessRequest {

    @NotBlank
    @Schema(description = "Claim ID for correlation", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Type of vehicle", example = "SEDAN", allowableValues = {"SEDAN", "SUV", "TRUCK", "MOTORCYCLE", "VAN"})
    private String vehicleType;

    @NotBlank
    @Schema(description = "Type of damage to assess", example = "FRONT_COLLISION",
            allowableValues = {"FRONT_COLLISION", "REAR_COLLISION", "SIDE_IMPACT", "HAIL", "FLOOD", "THEFT", "FIRE"})
    private String damageType;

    @NotBlank
    @Schema(description = "Local file path (e.g. C:\\\\images\\\\car.jpg) or public HTTPS URL to the damage image. " +
            "Local paths are automatically uploaded to Cloudinary and resolved to a permanent public URL.",
            example = "C:\\\\images\\\\car-damage.jpg")
    private String imageUrl;
}
