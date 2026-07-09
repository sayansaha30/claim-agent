package com.ibm.claimagent.damage;

import com.ibm.claimagent.common.ErrorResponse;
import com.ibm.claimagent.damage.dto.DamageAssessRequest;
import com.ibm.claimagent.damage.dto.DamageAssessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/damage")
@RequiredArgsConstructor
@Tag(name = "damage-service", description = "Vehicle damage assessment (mocked — watsonx.ai vision integration in Phase 3)")
public class DamageController {

    private final DamageAssessmentService damageAssessmentService;

    @PostMapping("/assess")
    @Operation(
            summary = "Assess vehicle damage",
            operationId = "assessDamage",
            description = "Submit damage type and optional image URL to receive a structured damage assessment. " +
                    "Returns damage category, affected parts, repair feasibility, and cost estimate.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Damage assessment complete",
                            content = @Content(schema = @Schema(implementation = DamageAssessResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<DamageAssessResponse> assessDamage(@Valid @RequestBody DamageAssessRequest request) {
        return ResponseEntity.ok(damageAssessmentService.assess(request));
    }
}
