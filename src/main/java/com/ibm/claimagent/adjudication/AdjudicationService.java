package com.ibm.claimagent.adjudication;

import com.ibm.claimagent.adjudication.dto.AdjudicationRequest;
import com.ibm.claimagent.adjudication.dto.AdjudicationResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AdjudicationService {

    public AdjudicationResponse decide(AdjudicationRequest request) {

        // Rule 1: Not covered by policy → reject immediately
        if (!request.isCovered()) {
            return AdjudicationResponse.builder()
                    .claimId(request.getClaimId())
                    .outcome("REJECTED")
                    .approvedAmount(0.0)
                    .reasonCodes(List.of("POLICY_NOT_COVERED"))
                    .notes("The incident type is not covered under policy " + request.getPolicyId())
                    .decidedAt(Instant.now().toString())
                    .reviewer("system-auto")
                    .build();
        }

        // Rule 2: HIGH fraud risk → escalate for manual review
        if ("HIGH".equalsIgnoreCase(request.getFraudRiskLevel())) {
            return AdjudicationResponse.builder()
                    .claimId(request.getClaimId())
                    .outcome("ESCALATED")
                    .approvedAmount(0.0)
                    .reasonCodes(List.of("HIGH_FRAUD_RISK"))
                    .notes("Claim flagged HIGH fraud risk. Assigned to senior adjuster for manual investigation.")
                    .decidedAt(Instant.now().toString())
                    .reviewer("manual-review-required")
                    .build();
        }

        // Rule 3: TOTAL_LOSS → approve at limits
        if ("TOTAL_LOSS".equalsIgnoreCase(request.getSeverity())) {
            double approved = Math.min(request.getTotalEstimate(), request.getLimits());
            return AdjudicationResponse.builder()
                    .claimId(request.getClaimId())
                    .outcome("APPROVED")
                    .approvedAmount(approved)
                    .reasonCodes(List.of("TOTAL_LOSS_APPROVED"))
                    .notes("Total loss determined. Approved at maximum coverage limit.")
                    .decidedAt(Instant.now().toString())
                    .reviewer("system-auto")
                    .build();
        }

        // Rule 4: Estimate exceeds limits → approve at cap
        if (request.getTotalEstimate() > request.getLimits()) {
            return AdjudicationResponse.builder()
                    .claimId(request.getClaimId())
                    .outcome("APPROVED")
                    .approvedAmount(request.getLimits())
                    .reasonCodes(List.of("COVERAGE_CAP_APPLIED"))
                    .notes("Estimate exceeded policy maximum. Approved at coverage cap of $" + request.getLimits())
                    .decidedAt(Instant.now().toString())
                    .reviewer("system-auto")
                    .build();
        }

        // Rule 5: Standard approval — estimate minus deductible
        double approvedAmount = Math.max(0, request.getTotalEstimate() - request.getDeductible());
        return AdjudicationResponse.builder()
                .claimId(request.getClaimId())
                .outcome("APPROVED")
                .approvedAmount(Math.round(approvedAmount * 100.0) / 100.0)
                .reasonCodes(List.of("STANDARD_APPROVAL"))
                .notes("Claim approved. Deductible of $" + request.getDeductible() + " applied.")
                .decidedAt(Instant.now().toString())
                .reviewer("system-auto")
                .build();
    }
}
