package com.ibm.claimagent.policy.dto;

import com.ibm.claimagent.policy.Vehicle;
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
@Schema(description = "Full policy details for a given policy ID")
public class PolicyResponse {

    @Schema(description = "Unique policy identifier", example = "POL-001")
    private String policyId;

    @Schema(description = "Customer ID associated with this policy", example = "CUST-001")
    private String customerId;

    @Schema(description = "Full name of the policy holder", example = "Jane Doe")
    private String holderName;

    @Schema(description = "Policy status", example = "ACTIVE", allowableValues = {"ACTIVE", "EXPIRED", "CANCELLED"})
    private String status;

    @Schema(description = "List of covered incident types", example = "[\"COLLISION\", \"HAIL\", \"FLOOD\"]")
    private List<String> coverageType;

    @Schema(description = "Policy deductible amount in USD", example = "500.00")
    private double deductible;

    @Schema(description = "Maximum coverage limit in USD", example = "50000.00")
    private double limits;

    @Schema(description = "Policy effective date (ISO-8601)", example = "2024-07-01")
    private String effectiveDate;

    @Schema(description = "Policy expiry date (ISO-8601)", example = "2025-12-31")
    private String expiryDate;

    @Schema(description = "Vehicle covered by this policy")
    private Vehicle vehicle;
}
