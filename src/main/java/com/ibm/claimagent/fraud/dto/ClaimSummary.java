package com.ibm.claimagent.fraud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Brief summary of a previous claim")
public class ClaimSummary {

    @Schema(description = "Claim ID", example = "HIST-001")
    private String claimId;

    @Schema(description = "Date claim was filed", example = "2024-03-10")
    private String filedDate;

    @Schema(description = "Incident type", example = "HAIL")
    private String incidentType;

    @Schema(description = "Settled amount in USD", example = "4200.00")
    private double settledAmount;

    @Schema(description = "Outcome of the claim", example = "APPROVED")
    private String outcome;
}
