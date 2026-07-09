package com.ibm.claimagent.fraud;

import com.ibm.claimagent.fraud.dto.ClaimSummary;
import com.ibm.claimagent.fraud.dto.FraudScoreRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FraudRuleEngine {

    private static final double HIGH_AMOUNT_THRESHOLD = 50_000.0;
    private static final double MEDIUM_AMOUNT_THRESHOLD = 20_000.0;
    private static final int HIGH_RECENT_CLAIMS_THRESHOLD = 2;

    public FraudRuleResult evaluate(FraudScoreRequest request, List<ClaimSummary> history) {
        double score = 0.0;
        List<String> reasons = new ArrayList<>();

        // Rule 1: High claimed amount
        if (request.getClaimedAmount() >= HIGH_AMOUNT_THRESHOLD) {
            score += 0.4;
            reasons.add("VERY_HIGH_CLAIM_AMOUNT");
        } else if (request.getClaimedAmount() >= MEDIUM_AMOUNT_THRESHOLD) {
            score += 0.2;
            reasons.add("HIGH_CLAIM_AMOUNT");
        }

        // Rule 2: Multiple recent claims
        long recentCount = history.stream()
                .filter(c -> c.getFiledDate().compareTo("2024-06-01") >= 0)
                .count();
        if (recentCount >= HIGH_RECENT_CLAIMS_THRESHOLD) {
            score += 0.3;
            reasons.add("MULTIPLE_RECENT_CLAIMS");
        }

        // Rule 3: Duplicate incident type in history
        boolean duplicate = history.stream()
                .anyMatch(c -> c.getIncidentType().equalsIgnoreCase(request.getIncidentType()));
        if (duplicate) {
            score += 0.15;
            reasons.add("DUPLICATE_INCIDENT_TYPE");
        }

        // Cap at 1.0
        score = Math.min(score, 1.0);

        String riskLevel;
        String recommendation;
        if (score >= 0.6) {
            riskLevel = "HIGH";
            recommendation = "Escalate to manual fraud investigation before processing";
        } else if (score >= 0.3) {
            riskLevel = "MEDIUM";
            recommendation = "Proceed with enhanced review and additional documentation";
        } else {
            riskLevel = "LOW";
            recommendation = "Proceed with standard automated review";
        }

        return new FraudRuleResult(score, riskLevel, reasons, recommendation);
    }

    public record FraudRuleResult(double score, String riskLevel, List<String> reasons, String recommendation) {}
}
