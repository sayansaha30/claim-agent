package com.ibm.claimagent.fraud;

import com.ibm.claimagent.fraud.dto.ClaimHistoryResponse;
import com.ibm.claimagent.fraud.dto.ClaimSummary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class FraudHistoryStore {

    private final Map<String, List<ClaimSummary>> history = new HashMap<>();

    public FraudHistoryStore() {
        seed();
    }

    private void seed() {
        // ── CUST-001 — one prior claim 14 months ago (LOW risk) ────────────
        history.put("CUST-001", List.of(
                ClaimSummary.builder()
                        .claimId("HIST-001")
                        .filedDate("2023-11-20")
                        .incidentType("HAIL")
                        .settledAmount(4200.0)
                        .outcome("APPROVED")
                        .build()
        ));

        // ── CUST-002 — three claims in last 12 months, duplicate COLLISION (HIGH risk) ──
        history.put("CUST-002", List.of(
                ClaimSummary.builder()
                        .claimId("HIST-002")
                        .filedDate("2024-09-05")
                        .incidentType("COLLISION")
                        .settledAmount(15000.0)
                        .outcome("APPROVED")
                        .build(),
                ClaimSummary.builder()
                        .claimId("HIST-003")
                        .filedDate("2025-01-10")
                        .incidentType("THEFT")
                        .settledAmount(22000.0)
                        .outcome("APPROVED")
                        .build(),
                ClaimSummary.builder()
                        .claimId("HIST-004")
                        .filedDate("2025-03-01")
                        .incidentType("COLLISION")
                        .settledAmount(9500.0)
                        .outcome("UNDER_REVIEW")
                        .build()
        ));

        // ── CUST-003 — no history (LOW risk) ───────────────────────────────
        history.put("CUST-003", new ArrayList<>());

        // ── CUST-004 — HIGH risk: 3 recent claims, duplicate HAIL, high amount ──
        history.put("CUST-004", List.of(
                ClaimSummary.builder()
                        .claimId("HIST-005")
                        .filedDate("2024-07-15")
                        .incidentType("HAIL")
                        .settledAmount(8000.0)
                        .outcome("APPROVED")
                        .build(),
                ClaimSummary.builder()
                        .claimId("HIST-006")
                        .filedDate("2024-10-20")
                        .incidentType("FLOOD")
                        .settledAmount(24000.0)
                        .outcome("APPROVED")
                        .build(),
                ClaimSummary.builder()
                        .claimId("HIST-007")
                        .filedDate("2025-02-14")
                        .incidentType("HAIL")
                        .settledAmount(7500.0)
                        .outcome("UNDER_REVIEW")
                        .build()
        ));

        // ── CUST-005 — HIGH risk: 2 recent claims + very high amount ───────
        history.put("CUST-005", List.of(
                ClaimSummary.builder()
                        .claimId("HIST-008")
                        .filedDate("2024-08-01")
                        .incidentType("FIRE")
                        .settledAmount(51000.0)
                        .outcome("APPROVED")
                        .build(),
                ClaimSummary.builder()
                        .claimId("HIST-009")
                        .filedDate("2025-01-05")
                        .incidentType("FIRE")
                        .settledAmount(38000.0)
                        .outcome("UNDER_REVIEW")
                        .build()
        ));

        // ── CUST-006 — MEDIUM risk: 2 recent claims (different types) ──────
        history.put("CUST-006", List.of(
                ClaimSummary.builder()
                        .claimId("HIST-010")
                        .filedDate("2024-09-12")
                        .incidentType("REAR_COLLISION")
                        .settledAmount(3200.0)
                        .outcome("APPROVED")
                        .build(),
                ClaimSummary.builder()
                        .claimId("HIST-011")
                        .filedDate("2025-01-18")
                        .incidentType("HAIL")
                        .settledAmount(2800.0)
                        .outcome("APPROVED")
                        .build()
        ));

        // ── CUST-007 — MEDIUM risk: one high-value claim ────────────────────
        history.put("CUST-007", List.of(
                ClaimSummary.builder()
                        .claimId("HIST-012")
                        .filedDate("2024-11-30")
                        .incidentType("SIDE_IMPACT")
                        .settledAmount(21000.0)
                        .outcome("APPROVED")
                        .build()
        ));

        // ── CUST-008 — LOW risk: single old approved claim ──────────────────
        history.put("CUST-008", List.of(
                ClaimSummary.builder()
                        .claimId("HIST-013")
                        .filedDate("2023-04-10")
                        .incidentType("HAIL")
                        .settledAmount(1900.0)
                        .outcome("APPROVED")
                        .build()
        ));

        // ── CUST-009 — LOW risk: no history ─────────────────────────────────
        history.put("CUST-009", new ArrayList<>());
    }

    public List<ClaimSummary> getHistory(String customerId) {
        return history.getOrDefault(customerId, new ArrayList<>());
    }

    public ClaimHistoryResponse buildHistoryResponse(String customerId) {
        List<ClaimSummary> all = getHistory(customerId);
        long recent = all.stream()
                .filter(c -> c.getFiledDate().compareTo("2024-06-01") >= 0)
                .count();
        return ClaimHistoryResponse.builder()
                .customerId(customerId)
                .totalClaims(all.size())
                .claimsLast12Months((int) recent)
                .previousClaims(all)
                .build();
    }
}
