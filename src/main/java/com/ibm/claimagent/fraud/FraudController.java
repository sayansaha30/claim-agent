package com.ibm.claimagent.fraud;

import com.ibm.claimagent.fraud.dto.*;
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
@RequiredArgsConstructor
@Tag(name = "fraud-service", description = "Fraud risk scoring and customer claim history")
public class FraudController {

    private final FraudService fraudService;

    @PostMapping("/fraud/score")
    @Operation(
            summary = "Score a claim for fraud risk",
            operationId = "scoreFraud",
            description = "Evaluate a claim against fraud rules and return a risk score (0.0–1.0), risk level, and specific flags",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Fraud score computed",
                            content = @Content(schema = @Schema(implementation = FraudScoreResponse.class)))
            })
    public ResponseEntity<FraudScoreResponse> scoreFraud(@Valid @RequestBody FraudScoreRequest request) {
        return ResponseEntity.ok(fraudService.score(request));
    }

    @GetMapping("/claims/history/{customerId}")
    @Operation(
            summary = "Get customer claim history",
            operationId = "getClaimHistory",
            description = "Retrieve all historical claims for a customer to support fraud detection and risk assessment",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Claim history retrieved",
                            content = @Content(schema = @Schema(implementation = ClaimHistoryResponse.class)))
            })
    public ResponseEntity<ClaimHistoryResponse> getClaimHistory(@PathVariable String customerId) {
        return ResponseEntity.ok(fraudService.getHistory(customerId));
    }
}
