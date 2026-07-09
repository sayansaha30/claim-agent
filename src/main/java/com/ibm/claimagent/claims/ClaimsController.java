package com.ibm.claimagent.claims;

import com.ibm.claimagent.claims.dto.*;
import com.ibm.claimagent.common.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/claims")
@RequiredArgsConstructor
@Tag(name = "claims-service", description = "First Notice of Loss (FNOL) submission and claim lifecycle management")
public class ClaimsController {

    private final ClaimsService claimsService;

    @PostMapping("/fnol")
    @Operation(
            summary = "Submit First Notice of Loss (FNOL)",
            operationId = "submitFnol",
            description = "Create a new claim by submitting initial incident details. Returns a unique claimId used for all subsequent operations.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Claim created",
                            content = @Content(schema = @Schema(implementation = FnolResponse.class)))
            })
    public ResponseEntity<FnolResponse> submitFnol(@Valid @RequestBody FnolRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(claimsService.submitFnol(request));
    }

    @GetMapping("/{claimId}")
    @Operation(
            summary = "Get claim details",
            operationId = "getClaim",
            description = "Retrieve full claim details including status and attached documents",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Claim found",
                            content = @Content(schema = @Schema(implementation = ClaimResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Claim not found",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<ClaimResponse> getClaim(@PathVariable String claimId) {
        return ResponseEntity.ok(claimsService.getClaim(claimId));
    }

    @PostMapping("/{claimId}/documents")
    @Operation(
            summary = "Upload a document to a claim",
            operationId = "addDocument",
            description = "Attach a supporting document (photo, police report, estimate) to an existing claim",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Document received",
                            content = @Content(schema = @Schema(implementation = DocumentResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Claim not found",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<DocumentResponse> addDocument(
            @PathVariable String claimId,
            @Valid @RequestBody DocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(claimsService.addDocument(claimId, request));
    }
}
