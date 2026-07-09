package com.ibm.claimagent.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Standard error response returned for all API failures")
public class ErrorResponse {

    @Schema(description = "Machine-readable error code", example = "POLICY_NOT_FOUND")
    private String errorCode;

    @Schema(description = "Human-readable error message", example = "Policy POL-999 was not found")
    private String message;

    @Schema(description = "Claim correlation ID if available", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890", nullable = true)
    private String claimId;
}
