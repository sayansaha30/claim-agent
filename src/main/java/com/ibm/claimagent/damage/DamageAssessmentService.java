package com.ibm.claimagent.damage;

import com.ibm.claimagent.claims.ClaimStore;
import com.ibm.claimagent.damage.IcaVisionClient.IcaDamageResult;
import com.ibm.claimagent.damage.dto.DamageAssessRequest;
import com.ibm.claimagent.damage.dto.DamageAssessResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DamageAssessmentService {

    private final ImageUploadService imageUploadService;
    private final ClaimStore claimStore;
    private final IcaVisionClient icaVisionClient;
    private final IcaProperties icaProperties;

    // Fallback mock templates — used when ICA is unavailable or no image provided
    private record MockTemplate(String severity, List<String> affectedParts, boolean repairFeasible,
                                double estimatedRepairCost, String assessmentNotes, double confidence) {}

    private static final Map<String, MockTemplate> MOCK_ASSESSMENTS = Map.of(
            "FRONT_COLLISION", new MockTemplate("MODERATE",
                    List.of("FRONT_BUMPER", "HOOD", "RADIATOR", "HEADLIGHTS"), true, 4800.0,
                    "Front-end collision with airbag deployment. Frame appears intact. Radiator replacement required.", 0.92),
            "REAR_COLLISION", new MockTemplate("MINOR",
                    List.of("REAR_BUMPER", "TRUNK_LID", "TAIL_LIGHTS"), true, 2200.0,
                    "Rear-end impact. No structural damage detected. Cosmetic and light assembly repair needed.", 0.88),
            "SIDE_IMPACT", new MockTemplate("SEVERE",
                    List.of("DRIVER_DOOR", "PASSENGER_DOOR", "SIDE_PANEL", "FRAME", "AIRBAGS"), true, 11500.0,
                    "T-bone collision with significant frame distortion. Both doors non-functional. Full airbag replacement.", 0.85),
            "HAIL", new MockTemplate("MINOR",
                    List.of("ROOF", "HOOD", "TRUNK", "WINDSHIELD"), true, 3100.0,
                    "Hail damage with numerous dents across roof and hood. Windshield replacement required.", 0.95),
            "FLOOD", new MockTemplate("SEVERE",
                    List.of("ENGINE", "ELECTRICAL_SYSTEM", "INTERIOR", "UNDERCARRIAGE"), false, 28000.0,
                    "Flood water above engine level. Electrical system shorted. Engine hydrolocked. Total loss likely.", 0.72),
            "THEFT", new MockTemplate("MODERATE",
                    List.of("IGNITION", "STEERING_COLUMN", "DOOR_LOCKS", "WINDOWS"), true, 3800.0,
                    "Vehicle recovered after theft. Ignition and steering column damaged. All windows intact.", 0.80),
            "FIRE", new MockTemplate("TOTAL_LOSS",
                    List.of("ENGINE", "INTERIOR", "ELECTRICAL_SYSTEM", "BODY_PANELS", "FUEL_SYSTEM"), false, 35000.0,
                    "Engine compartment fire spread to passenger cabin. Total loss declared. No salvageable components.", 0.88)
    );

    public DamageAssessResponse assess(DamageAssessRequest request) {

        // Step 1: Resolve imageUrl — upload to Cloudinary if it is a local file path.
        // Returns a permanent HTTPS URL (or null if input is blank).
        String publicImageUrl = imageUploadService.uploadIfLocal(request.getImageUrl());

        // Step 2: Persist the Cloudinary URL against the claim so it is permanently
        // retrievable via GET /claims/{claimId} → damagePhotos[].
        if (StringUtils.hasText(publicImageUrl)) {
            log.debug("Saving damage photo URL to claim {}: {}", request.getClaimId(), publicImageUrl);
            claimStore.addDamagePhoto(request.getClaimId(), publicImageUrl);
        }

        // Step 3: Attempt real AI assessment via ICA vision model.
        // If successful → return AI result with model name in modelUsed field.
        // If ICA fails for any reason → silently fall back to mock (Step 4).
        if (StringUtils.hasText(publicImageUrl)) {
            IcaDamageResult aiResult = icaVisionClient.analyzeImage(
                    publicImageUrl, request.getVehicleType(), request.getDamageType());

            if (aiResult != null) {
                log.debug("ICA assessment succeeded for claim {} using model {}",
                        request.getClaimId(), icaProperties.getModel());
                return DamageAssessResponse.builder()
                        .claimId(request.getClaimId())
                        .severity(aiResult.severity())
                        .affectedParts(aiResult.affectedParts())
                        .repairFeasible(aiResult.repairFeasible())
                        .estimatedRepairCost(aiResult.estimatedRepairCost())
                        .assessmentNotes(aiResult.assessmentNotes())
                        .modelUsed(icaProperties.getModel() + " (ICA)")
                        .confidence(aiResult.confidence())
                        .uploadedImageUrl(publicImageUrl)
                        .build();
            }

            // ICA returned null — fall back to mock with explicit label
            log.warn("ICA assessment returned null for claim {} — using mock fallback", request.getClaimId());
        }

        // Step 4: Mock fallback — used when no image provided OR ICA failed.
        // modelUsed clearly indicates which path ran so callers can tell.
        String mockLabel = StringUtils.hasText(publicImageUrl) ? "mock-v1 (fallback)" : "mock-v1";
        MockTemplate template = MOCK_ASSESSMENTS.getOrDefault(
                request.getDamageType().toUpperCase(),
                new MockTemplate("MINOR", List.of("UNKNOWN"), true, 1000.0,
                        "Assessment completed. Damage type not specifically recognised; defaulting to MINOR.", 0.60)
        );

        return DamageAssessResponse.builder()
                .claimId(request.getClaimId())
                .severity(template.severity())
                .affectedParts(template.affectedParts())
                .repairFeasible(template.repairFeasible())
                .estimatedRepairCost(template.estimatedRepairCost())
                .assessmentNotes(template.assessmentNotes())
                .modelUsed(mockLabel)
                .confidence(template.confidence())
                .uploadedImageUrl(publicImageUrl)
                .build();
    }
}
