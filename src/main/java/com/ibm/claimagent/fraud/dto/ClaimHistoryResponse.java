package com.ibm.claimagent.fraud.dto;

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
@Schema(description = "Historical claims record for a customer")
public class ClaimHistoryResponse {

    @Schema(description = "Customer ID", example = "CUST-001")
    private String customerId;

    @Schema(description = "Total number of claims ever filed", example = "3")
    private int totalClaims;

    @Schema(description = "Number of claims filed in the last 12 months", example = "1")
    private int claimsLast12Months;

    @Schema(description = "Summary of previous claims")
    private List<ClaimSummary> previousClaims;
}
