package com.ibm.claimagent.policy;

import com.ibm.claimagent.common.ErrorResponse;
import com.ibm.claimagent.policy.dto.CoverageCheckRequest;
import com.ibm.claimagent.policy.dto.CoverageCheckResponse;
import com.ibm.claimagent.policy.dto.PolicyResponse;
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
@RequestMapping("/policies")
@RequiredArgsConstructor
@Tag(name = "policy-service", description = "Policy lookup and coverage verification")
public class PolicyController {

    private final PolicyService policyService;

    @GetMapping("/{policyId}")
    @Operation(
            summary = "Get policy details",
            operationId = "getPolicy",
            description = "Retrieve full policy details including coverage types, deductible, and status",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Policy found",
                            content = @Content(schema = @Schema(implementation = PolicyResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Policy not found",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<PolicyResponse> getPolicy(@PathVariable String policyId) {
        return ResponseEntity.ok(policyService.getPolicy(policyId));
    }

    @PostMapping("/{policyId}/coverage-check")
    @Operation(
            summary = "Check coverage for an incident",
            operationId = "checkCoverage",
            description = "Verify whether a specific incident type and estimated amount is covered under a policy",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Coverage check result",
                            content = @Content(schema = @Schema(implementation = CoverageCheckResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Policy not found",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "422", description = "Policy expired or cancelled",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<CoverageCheckResponse> checkCoverage(
            @PathVariable String policyId,
            @Valid @RequestBody CoverageCheckRequest request) {
        return ResponseEntity.ok(policyService.checkCoverage(policyId, request));
    }
}
