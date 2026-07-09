package com.ibm.claimagent.policy;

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
public class Policy {
    private String policyId;
    private String customerId;
    private String holderName;
    private String status;
    private List<String> coverageType;
    private double deductible;
    private double limits;
    private String effectiveDate;
    private String expiryDate;
    private Vehicle vehicle;
}
