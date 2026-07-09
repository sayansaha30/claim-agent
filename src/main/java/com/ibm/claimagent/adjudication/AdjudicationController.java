package com.ibm.claimagent.adjudication;

import com.ibm.claimagent.adjudication.dto.AdjudicationRequest;
import com.ibm.claimagent.adjudication.dto.AdjudicationResponse;
import com.ibm.claimagent.common.ErrorResponse;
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
@RequestMapping("/adjudication")
@RequiredArgsConstructor
@Tag(name = "adjudication-service", description = "Final claim decision — approve, reject, or escalate based on all evidence")
public class AdjudicationController {

    private final AdjudicationService adjudicationService;

    @PostMapping("/decide")
    @Operation(
            summary = "Make adjudication decision",
            operationId = "adjudicateClaim",
            description = "Apply decision rules to produce a final APPROVED, REJECTED, or ESCALATED outcome for a claim. " +
                    "Requires coverage status, fraud risk level, damage category, and cost estimate.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Decision made",
                            content = @Content(schema = @Schema(implementation = AdjudicationResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<AdjudicationResponse> decide(@Valid @RequestBody AdjudicationRequest request) {
        return ResponseEntity.ok(adjudicationService.decide(request));
    }
}
