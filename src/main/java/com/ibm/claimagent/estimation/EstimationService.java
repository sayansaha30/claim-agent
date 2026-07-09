package com.ibm.claimagent.estimation;

import com.ibm.claimagent.estimation.dto.EstimateRequest;
import com.ibm.claimagent.estimation.dto.EstimateResponse;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class EstimationService {

    private static final Map<String, Double> BASE_PARTS_COST = Map.of(
            "MINOR", 500.0,
            "MODERATE", 3000.0,
            "SEVERE", 10000.0,
            "TOTAL_LOSS", 25000.0
    );

    private static final Map<String, Integer> LABOR_HOURS = Map.of(
            "MINOR", 4,
            "MODERATE", 20,
            "SEVERE", 60,
            "TOTAL_LOSS", 0
    );

    private static final double LABOR_RATE = 120.0;

    private static final Map<String, Double> REGIONAL_FACTORS = Map.of(
            "NORTHEAST", 1.15,
            "SOUTHEAST", 0.95,
            "MIDWEST", 1.00,
            "WEST", 1.20
    );

    public EstimateResponse calculate(EstimateRequest request) {
        String category = request.getSeverity().toUpperCase();

        double partsCost = BASE_PARTS_COST.getOrDefault(category, 500.0);
        int hours = LABOR_HOURS.getOrDefault(category, 4);
        double laborCost = hours * LABOR_RATE;

        String region = (request.getRegion() != null && !request.getRegion().isBlank())
                ? request.getRegion().toUpperCase() : "MIDWEST";
        double regionalFactor = REGIONAL_FACTORS.getOrDefault(region, 1.0);

        double total = Math.round((partsCost + laborCost) * regionalFactor * 100.0) / 100.0;

        return EstimateResponse.builder()
                .claimId(request.getClaimId())
                .estimateId("EST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .partsCost(partsCost)
                .laborCost(laborCost)
                .regionalAdjustmentFactor(regionalFactor)
                .totalEstimate(total)
                .currency("USD")
                .build();
    }
}
