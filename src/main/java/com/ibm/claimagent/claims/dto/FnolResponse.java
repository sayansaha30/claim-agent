package com.ibm.claimagent.claims.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response after submitting a First Notice of Loss")
public class FnolResponse {

    @Schema(description = "Unique claim identifier — use this for all subsequent API calls", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Initial claim status", example = "SUBMITTED")
    private String status;

    @Schema(description = "Confirmation message", example = "Claim submitted successfully. Your claim ID is a1b2c3d4-...")
    private String message;
}
