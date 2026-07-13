package com.ibm.claimagent.damage.dto;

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
@Schema(description = "Structured damage assessment result")
public class DamageAssessResponse {

    @Schema(description = "Claim ID for correlation", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Damage severity", example = "MODERATE",
            allowableValues = {"MINOR", "MODERATE", "SEVERE", "TOTAL_LOSS"})
    private String severity;

    @Schema(description = "List of vehicle parts affected", example = "[\"FRONT_BUMPER\", \"HOOD\", \"RADIATOR\"]")
    private List<String> affectedParts;

    @Schema(description = "Whether repair is feasible (false = total loss recommended)", example = "true")
    private boolean repairFeasible;

    @Schema(description = "Estimated repair cost in USD", example = "4800.00")
    private double estimatedRepairCost;

    @Schema(description = "Assessment notes and observations")
    private String assessmentNotes;

    @Schema(description = "Model used for assessment", example = "mock-v1")
    private String modelUsed;

    @Schema(description = "Assessment confidence score from 0.0 (low confidence) to 1.0 (high confidence)", example = "0.92")
    private double confidence;

    @Schema(description = "Permanent public Cloudinary URL of the uploaded damage image. " +
            "Populated when a local file path was provided in imageUrl. " +
            "Use this URL to view or reference the image in future — it is also stored in the claim's damagePhotos list (GET /claims/{claimId}).",
            example = "https://res.cloudinary.com/nty0rzhc/image/upload/v1234567890/car-damage.jpg")
    private String uploadedImageUrl;
}
