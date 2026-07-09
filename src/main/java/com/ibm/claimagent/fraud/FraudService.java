package com.ibm.claimagent.fraud;

import com.ibm.claimagent.fraud.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FraudService {

    private final FraudRuleEngine ruleEngine;
    private final FraudHistoryStore historyStore;

    public FraudScoreResponse score(FraudScoreRequest request) {
        List<com.ibm.claimagent.fraud.dto.ClaimSummary> history =
                historyStore.getHistory(request.getCustomerId());

        FraudRuleEngine.FraudRuleResult result = ruleEngine.evaluate(request, history);

        return FraudScoreResponse.builder()
                .claimId(request.getClaimId())
                .score(Math.round(result.score() * 100.0) / 100.0)
                .riskLevel(result.riskLevel())
                .reasons(result.reasons())
                .recommendation(result.recommendation())
                .build();
    }

    public ClaimHistoryResponse getHistory(String customerId) {
        return historyStore.buildHistoryResponse(customerId);
    }
}
