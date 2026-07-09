package com.ibm.claimagent.policy;

import com.ibm.claimagent.common.BusinessException;
import com.ibm.claimagent.common.ResourceNotFoundException;
import com.ibm.claimagent.policy.dto.CoverageCheckRequest;
import com.ibm.claimagent.policy.dto.CoverageCheckResponse;
import com.ibm.claimagent.policy.dto.PolicyResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyStore policyStore;

    public PolicyResponse getPolicy(String policyId) {
        Policy policy = requirePolicy(policyId);
        return toResponse(policy);
    }

    public CoverageCheckResponse checkCoverage(String policyId, CoverageCheckRequest request) {
        Policy policy = requirePolicy(policyId);

        if ("EXPIRED".equals(policy.getStatus())) {
            throw new BusinessException(
                    "POLICY_EXPIRED",
                    "Policy " + policyId + " has expired and cannot be used for new claims",
                    422);
        }
        if ("CANCELLED".equals(policy.getStatus())) {
            throw new BusinessException(
                    "POLICY_CANCELLED",
                    "Policy " + policyId + " has been cancelled",
                    422);
        }

        List<String> covered = policy.getCoverageType();
        boolean isCovered = covered.stream()
                .anyMatch(c -> c.equalsIgnoreCase(request.getIncidentType()));

        if (!isCovered) {
            return CoverageCheckResponse.builder()
                    .covered(false)
                    .deductible(0)
                    .coveredAmount(0)
                    .reason(request.getIncidentType() + " is not covered under policy " + policyId)
                    .build();
        }

        double coveredAmount = Math.max(0,
                Math.min(request.getEstimatedAmount(), policy.getLimits()) - policy.getDeductible());

        return CoverageCheckResponse.builder()
                .covered(true)
                .deductible(policy.getDeductible())
                .coveredAmount(coveredAmount)
                .reason(request.getIncidentType() + " is covered under policy " + policyId
                        + " (effective " + policy.getEffectiveDate() + " to " + policy.getExpiryDate()
                        + ") up to $" + policy.getLimits())
                .build();
    }

    private Policy requirePolicy(String policyId) {
        Policy policy = policyStore.findById(policyId);
        if (policy == null) {
            throw new ResourceNotFoundException("POLICY_NOT_FOUND",
                    "Policy " + policyId + " was not found");
        }
        return policy;
    }

    private PolicyResponse toResponse(Policy p) {
        return PolicyResponse.builder()
                .policyId(p.getPolicyId())
                .customerId(p.getCustomerId())
                .holderName(p.getHolderName())
                .status(p.getStatus())
                .coverageType(p.getCoverageType())
                .deductible(p.getDeductible())
                .limits(p.getLimits())
                .effectiveDate(p.getEffectiveDate())
                .expiryDate(p.getExpiryDate())
                .vehicle(p.getVehicle())
                .build();
    }
}
