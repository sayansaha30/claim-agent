package com.ibm.claimagent.adjudication.dto;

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
@Schema(description = "Final adjudication decision for a claim")
public class AdjudicationResponse {

    @Schema(description = "Claim ID", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String claimId;

    @Schema(description = "Final outcome", example = "APPROVED", allowableValues = {"APPROVED", "REJECTED", "ESCALATED"})
    private String outcome;

    @Schema(description = "Amount approved for payment in USD (0 if rejected or escalated)", example = "5135.00")
    private double approvedAmount;

    @Schema(description = "Machine-readable reason codes for the decision", example = "[\"STANDARD_APPROVAL\"]")
    private List<String> reasonCodes;

    @Schema(description = "Human-readable decision notes", example = "Claim approved. Deductible of $500 applied.")
    private String notes;

    @Schema(description = "Decision timestamp (ISO-8601)", example = "2025-01-15T14:32:00Z")
    private String decidedAt;

    @Schema(description = "Reviewer identifier — system-auto for automated decisions, manual-review-required for escalations",
            example = "system-auto")
    private String reviewer;
}
