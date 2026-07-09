package com.ibm.claimagent.damage;

import com.ibm.claimagent.damage.dto.DamageAssessRequest;
import com.ibm.claimagent.damage.dto.DamageAssessResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DamageAssessmentService {

    // -------------------------------------------------------------------------
    // TODO: Replace mock responses with watsonx.ai vision model call
    //
    //  Future integration pattern:
    //    WatsonxAiClient client = new WatsonxAiClient(apiKey, projectId);
    //    String prompt = buildDamagePrompt(request.getImageUrl(), request.getDamageType());
    //    WatsonxResponse raw = client.generate(modelId, prompt);
    //    return parseDamageResponse(raw.getResults().get(0).getText(), request.getClaimId());
    //
    //  Suggested model: ibm/granite-20b-code-instruct-r1 or a custom fine-tuned
    //  vision model deployed in watsonx.ai.
    //  imageUrl should be converted to base64 or passed as a URL depending on
    //  the vision model's input format.
    // -------------------------------------------------------------------------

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
        MockTemplate template = MOCK_ASSESSMENTS.getOrDefault(
                request.getDamageType().toUpperCase(),
                new MockTemplate("MINOR", List.of("UNKNOWN"), true, 1000.0,
                        "Assessment completed. Damage type not specifically recognized; defaulting to MINOR.", 0.60)
        );

        return DamageAssessResponse.builder()
                .claimId(request.getClaimId())
                .severity(template.severity())
                .affectedParts(template.affectedParts())
                .repairFeasible(template.repairFeasible())
                .estimatedRepairCost(template.estimatedRepairCost())
                .assessmentNotes(template.assessmentNotes())
                .modelUsed("mock-v1")
                .confidence(template.confidence())
                .build();
    }
}
