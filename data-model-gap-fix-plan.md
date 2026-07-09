# Data Model Gap Fix Plan

## Top-Level Overview

**Goal:** Reconcile the implemented Spring Boot APIs against the Phase 1 data model specification. All 12 required REST endpoints are present and functional. The gaps are at the field/entity level: missing fields on existing models, naming mismatches between spec and implementation, thin seed data, and the absence of a `vehicle` sub-object on `Policy`.

**Approach:**
- Hard rename all misnamed fields to exactly match the spec (clean break — Postman collection will also be updated)
- Add all missing fields to their respective entities and DTOs
- Expand seed data in the in-memory stores to 10–15 policies and richer fraud histories
- No new endpoints are added

**Decisions locked in:**
- Naming mismatches: hard rename everywhere, including `EstimateRequest.damageCategory` → `severity`
- Postman collection: update as part of this plan
- Postgres / watsonx.data / vision model: out of scope, deferred to Phase 3

**Non-goals:**
- Adding new endpoints
- Authentication/authorization
- Postgres or lakehouse integration

---

## Sub-Tasks

---

### Sub-Task 1 — Add `Vehicle` sub-object to `Policy`

**Intent:** The spec defines `Policy.vehicle` as a required sub-object. Currently `Policy.java` has no vehicle information. Adding it closes the most significant spec gap and enriches policy coverage checks.

**Expected Outcomes:**
- New `Vehicle.java` class exists in `com.ibm.claimagent.policy` with fields: `make`, `model`, `year`, `vin`, `type`
- `Policy.java` has a `vehicle: Vehicle` field
- `PolicyResponse.java` DTO includes the `vehicle` sub-object
- `PolicyStore.java` seed data includes vehicle details on all seeded policies
- `GET /policies/{policyId}` response body contains a populated `vehicle` block

**Todo List:**
1. Create `src/main/java/com/ibm/claimagent/policy/Vehicle.java` with Lombok `@Data @Builder @NoArgsConstructor @AllArgsConstructor` and fields: `make (String)`, `model (String)`, `year (int)`, `vin (String)`, `type (String)` with `@Schema` annotations
2. Add `vehicle: Vehicle` field to `Policy.java`
3. Add `vehicle: Vehicle` field to `PolicyResponse.java`
4. Update `PolicyStore.java` seed data — populate vehicle on all 3 existing policies
5. Confirm `PolicyService.getPolicy()` maps `vehicle` through to `PolicyResponse` (it should if using Lombok builder copy or manual mapping)

**Relevant Context:**
- [`Policy.java`](src/main/java/com/ibm/claimagent/policy/Policy.java)
- [`PolicyResponse.java`](src/main/java/com/ibm/claimagent/policy/dto/PolicyResponse.java)
- [`PolicyStore.java`](src/main/java/com/ibm/claimagent/policy/PolicyStore.java)
- [`PolicyService.java`](src/main/java/com/ibm/claimagent/policy/PolicyService.java)

**Status:** [x] done

---

### Sub-Task 2 — Add `effectiveDate` to `Policy`

**Intent:** The spec requires `effectiveDate` on Policy alongside `expiryDate`. This field lets the agent verify a policy was in effect on the loss date. Currently only `expiryDate` is present.

**Expected Outcomes:**
- `Policy.java` has `effectiveDate: String` (ISO-8601 date)
- `PolicyResponse.java` includes `effectiveDate`
- `PolicyStore.java` seed data populates `effectiveDate` for all policies
- `CoverageCheckResponse.reason` string can reference effective date when relevant

**Todo List:**
1. Add `effectiveDate: String` to `Policy.java` with `@Schema` annotation
2. Add `effectiveDate: String` to `PolicyResponse.java`
3. Update `PolicyStore.java` seed data with realistic `effectiveDate` for each existing policy
4. Optionally update `PolicyService.checkCoverage()` to include effective date in the reason string for clarity

**Relevant Context:**
- [`Policy.java`](src/main/java/com/ibm/claimagent/policy/Policy.java)
- [`PolicyResponse.java`](src/main/java/com/ibm/claimagent/policy/dto/PolicyResponse.java)
- [`PolicyStore.java`](src/main/java/com/ibm/claimagent/policy/PolicyStore.java)
- [`PolicyService.java`](src/main/java/com/ibm/claimagent/policy/PolicyService.java)

**Status:** [x] done

---

### Sub-Task 3 — Hard-rename mismatched fields to match the spec exactly

**Intent:** Seven fields across five entities are named differently than the spec. Because watsonx Orchestrate imports tools from OpenAPI definitions and agents reason over field names, mismatches cause ambiguity. All are hard-renamed — a clean break. The Postman collection is updated separately in Sub-Task 7.

**Renames to apply:**

| File | Old Name | New Name |
|---|---|---|
| `Claim.java`, `FnolRequest.java`, `ClaimResponse.java`, `ClaimsService.java` | `incidentDate` | `lossDate` |
| `Claim.java`, `FnolRequest.java`, `ClaimResponse.java`, `ClaimsService.java` | `location` | `lossLocation` |
| `FraudScoreResponse.java`, `FraudService.java`, `FraudRuleEngine.java` | `riskScore` | `score` |
| `FraudScoreResponse.java`, `FraudService.java`, `FraudRuleEngine.java` | `flags` | `reasons` |
| `DamageAssessResponse.java`, `DamageAssessmentService.java`, `EstimateRequest.java`, `EstimationService.java` | `damageCategory` | `severity` |
| `EstimateResponse.java`, `EstimationService.java` | `basePartsCost` | `partsCost` |
| `AdjudicationResponse.java`, `AdjudicationService.java` | `decision` | `outcome` |

**Expected Outcomes:**
- All renamed fields compile cleanly with no remaining references to old names
- OpenAPI spec at `/openapi.json` reflects new field names
- All service logic continues to work identically (pure rename, no logic change)

**Todo List:**
1. Rename `incidentDate` → `lossDate` and `location` → `lossLocation` in `Claim.java`, `FnolRequest.java`, `ClaimResponse.java`, `ClaimsService.java`
2. Rename `riskScore` → `score` and `flags` → `reasons` in `FraudScoreResponse.java`, `FraudService.java`, `FraudRuleEngine.java` (and the inner `FraudRuleResult` record if it exists)
3. Rename `damageCategory` → `severity` in `DamageAssessResponse.java`, `DamageAssessmentService.java`, `EstimateRequest.java`, `EstimationService.java`
4. Rename `basePartsCost` → `partsCost` in `EstimateResponse.java`, `EstimationService.java`
5. Rename `decision` → `outcome` in `AdjudicationResponse.java`, `AdjudicationService.java`
6. Do a codebase-wide grep for each old name to catch any remaining references (e.g. in `@Schema` example strings)

**Relevant Context:**
- [`Claim.java`](src/main/java/com/ibm/claimagent/claims/Claim.java)
- [`FnolRequest.java`](src/main/java/com/ibm/claimagent/claims/dto/FnolRequest.java)
- [`ClaimResponse.java`](src/main/java/com/ibm/claimagent/claims/dto/ClaimResponse.java)
- [`ClaimsService.java`](src/main/java/com/ibm/claimagent/claims/ClaimsService.java)
- [`FraudScoreResponse.java`](src/main/java/com/ibm/claimagent/fraud/dto/FraudScoreResponse.java)
- [`FraudService.java`](src/main/java/com/ibm/claimagent/fraud/FraudService.java)
- [`FraudRuleEngine.java`](src/main/java/com/ibm/claimagent/fraud/FraudRuleEngine.java)
- [`DamageAssessResponse.java`](src/main/java/com/ibm/claimagent/damage/dto/DamageAssessResponse.java)
- [`DamageAssessmentService.java`](src/main/java/com/ibm/claimagent/damage/DamageAssessmentService.java)
- [`EstimateRequest.java`](src/main/java/com/ibm/claimagent/estimation/dto/EstimateRequest.java)
- [`EstimateResponse.java`](src/main/java/com/ibm/claimagent/estimation/dto/EstimateResponse.java)
- [`EstimationService.java`](src/main/java/com/ibm/claimagent/estimation/EstimationService.java)
- [`AdjudicationResponse.java`](src/main/java/com/ibm/claimagent/adjudication/dto/AdjudicationResponse.java)
- [`AdjudicationService.java`](src/main/java/com/ibm/claimagent/adjudication/AdjudicationService.java)

**Status:** [x] done

---

### Sub-Task 4 — Add missing spec fields: `confidence`, `reasonCodes[]`, `reviewer`, `damagePhotos[]`

**Intent:** Four spec-required fields are absent and carry distinct semantic meaning for agent reasoning:
- `DamageAssessment.confidence` — agents express uncertainty; low confidence should trigger escalation
- `Decision.reasonCodes[]` — machine-readable array of reason codes (the spec explicitly requires an array, not a single string)
- `Decision.reviewer` — identifies system/human reviewer for governance audit trail
- `Claim.damagePhotos[]` — direct photo URLs on the claim entity; spec requires this alongside document uploads

**Expected Outcomes:**
- `DamageAssessResponse` has `confidence: double` (0.0–1.0) populated by mock service
- `AdjudicationResponse` has `reasonCodes: List<String>` (replaces/supplements single `rejectionReason`) and `reviewer: String`
- `Claim.java` has `damagePhotos: List<String>` initialized to empty list
- `FnolRequest.java` accepts optional `damagePhotos: List<String>`
- `ClaimResponse.java` includes `damagePhotos`
- All services populate these fields with meaningful values

**Todo List:**
1. Add `confidence: double` to `DamageAssessResponse.java` with `@Schema` describing the 0.0–1.0 range
2. Update `DamageAssessmentService` to set `confidence` per damage type (e.g. FRONT_COLLISION=0.92, REAR_COLLISION=0.88, SIDE_IMPACT=0.85, HAIL=0.95, FLOOD=0.72, THEFT=0.80, FIRE=0.88)
3. Add `reasonCodes: List<String>` to `AdjudicationResponse.java` with `@Schema`; keep existing `rejectionReason` as-is for backward compat or remove (decision: remove since we are doing hard renames)
4. Add `reviewer: String` to `AdjudicationResponse.java`
5. Update `AdjudicationService` to populate `reasonCodes` and `reviewer` in every decision branch:
   - REJECTED (not covered): `reasonCodes=["POLICY_NOT_COVERED"]`, `reviewer="system-auto"`
   - ESCALATED (fraud): `reasonCodes=["HIGH_FRAUD_RISK"]`, `reviewer="manual-review-required"`
   - TOTAL_LOSS: `reasonCodes=["TOTAL_LOSS_APPROVED"]`, `reviewer="system-auto"`
   - Capped: `reasonCodes=["COVERAGE_CAP_APPLIED"]`, `reviewer="system-auto"`
   - Standard: `reasonCodes=["STANDARD_APPROVAL"]`, `reviewer="system-auto"`
6. Add `damagePhotos: List<String>` to `Claim.java` (default empty list)
7. Add optional `damagePhotos: List<String>` to `FnolRequest.java`
8. Add `damagePhotos: List<String>` to `ClaimResponse.java`
9. Update `ClaimsService.submitFnol()` to copy `damagePhotos` from request to claim (null-safe, default to empty list)
10. Confirm `ClaimsService.getClaim()` includes `damagePhotos` in the response

**Relevant Context:**
- [`DamageAssessResponse.java`](src/main/java/com/ibm/claimagent/damage/dto/DamageAssessResponse.java)
- [`DamageAssessmentService.java`](src/main/java/com/ibm/claimagent/damage/DamageAssessmentService.java)
- [`AdjudicationResponse.java`](src/main/java/com/ibm/claimagent/adjudication/dto/AdjudicationResponse.java)
- [`AdjudicationService.java`](src/main/java/com/ibm/claimagent/adjudication/AdjudicationService.java)
- [`Claim.java`](src/main/java/com/ibm/claimagent/claims/Claim.java)
- [`FnolRequest.java`](src/main/java/com/ibm/claimagent/claims/dto/FnolRequest.java)
- [`ClaimResponse.java`](src/main/java/com/ibm/claimagent/claims/dto/ClaimResponse.java)
- [`ClaimsService.java`](src/main/java/com/ibm/claimagent/claims/ClaimsService.java)

**Status:** [x] done

---

### Sub-Task 5 — Expand seed data to 10–15 policies with richer fraud histories

**Intent:** The spec requires 10–20 seeded policies and "a handful of claim histories with planted fraud patterns." Currently only 3 policies and 3 customer histories exist. Richer data is essential for demo storytelling and for exercising all agent decision branches.

**Expected Outcomes:**
- `PolicyStore` contains 12–15 policies (CUST-001 through CUST-014) covering:
  - Varied vehicles: sedans, SUVs, trucks, a motorcycle
  - Varied coverage combos: some collision-only, some comprehensive, some minimal
  - Varied statuses: 9–10 ACTIVE, 2 EXPIRED, 1 CANCELLED
  - Varied deductibles ($250, $500, $750, $1,000, $1,500) and coverage limits
- `FraudHistoryStore` contains 6–8 customer histories including:
  - 2 customers with **planted HIGH-risk patterns** (3+ recent claims, duplicate incident types, amounts ≥$20k)
  - 2 customers with **MEDIUM-risk patterns** (2 recent claims or one high amount)
  - 2 customers with clean LOW-risk history
- All new seed policies include the new `vehicle` and `effectiveDate` fields (from Sub-Tasks 1 & 2)

**Todo List:**
1. Expand `PolicyStore.seed()` — add CUST-004 through CUST-014 with varied vehicles, coverage, deductibles, and statuses; all with `vehicle` and `effectiveDate` populated
2. Expand `FraudHistoryStore.seed()` — add histories for CUST-004, CUST-005 (HIGH risk), CUST-006, CUST-007 (MEDIUM risk), CUST-008, CUST-009 (LOW risk)
3. Verify fraud rule thresholds fire correctly against new seed data by tracing through `FraudRuleEngine` logic manually before committing
4. Ensure CUST-002's existing HIGH-risk seed still scores HIGH after the field renames from Sub-Task 3

**Note:** This sub-task depends on Sub-Tasks 1 and 2 being complete first (since new seed records must include `vehicle` and `effectiveDate`).

**Relevant Context:**
- [`PolicyStore.java`](src/main/java/com/ibm/claimagent/policy/PolicyStore.java)
- [`FraudHistoryStore.java`](src/main/java/com/ibm/claimagent/fraud/FraudHistoryStore.java)
- [`FraudRuleEngine.java`](src/main/java/com/ibm/claimagent/fraud/FraudRuleEngine.java)

**Status:** [x] done

---

### Sub-Task 6 — Align `Policy.coverageType` naming (singular vs. plural)

**Intent:** The spec says `coverageType` (singular), the implementation uses `coverageTypes` (plural list). The plural list is architecturally better but the OpenAPI field name should match the spec. This is a minor but clean-up rename.

**Expected Outcomes:**
- `Policy.coverageTypes` renamed to `coverageType` in the entity and `PolicyResponse`
- `PolicyService.checkCoverage()` logic updated to reference the renamed field
- `CoverageCheckResponse.reason` strings updated if they reference the field name

**Todo List:**
1. Rename `coverageTypes` → `coverageType` in `Policy.java`
2. Rename in `PolicyResponse.java`
3. Update all usages in `PolicyService.java` (coverage type lookup)
4. Update `PolicyStore.java` seed builder calls

**Relevant Context:**
- [`Policy.java`](src/main/java/com/ibm/claimagent/policy/Policy.java)
- [`PolicyResponse.java`](src/main/java/com/ibm/claimagent/policy/dto/PolicyResponse.java)
- [`PolicyService.java`](src/main/java/com/ibm/claimagent/policy/PolicyService.java)
- [`PolicyStore.java`](src/main/java/com/ibm/claimagent/policy/PolicyStore.java)

**Status:** [x] done

---

### Sub-Task 7 — Rename `maxCoverage` → `limits` on `Policy` and update Postman collection

**Intent:** The spec names the coverage limit field `limits`. The implementation uses `maxCoverage`. This affects `Policy`, `PolicyResponse`, `AdjudicationRequest`, and the Postman collection. Combined with a final Postman collection update for all renamed fields from Sub-Tasks 3–6.

**Expected Outcomes:**
- `Policy.maxCoverage` renamed to `limits` in the entity, `PolicyResponse`, `AdjudicationRequest`, and all services that reference it
- `claim-agent-postman-collection.json` updated with: new `vehicle` block in policy seed, all renamed request/response field names, new `damagePhotos` field in FNOL example
- No old field names remain anywhere in the codebase or collection

**Todo List:**
1. Rename `maxCoverage` → `limits` in `Policy.java`
2. Rename in `PolicyResponse.java`
3. Update `PolicyService.checkCoverage()` — it currently reads `policy.getMaxCoverage()` when building the response
4. Rename in `AdjudicationRequest.java` (which currently takes `maxCoverage` as an input field)
5. Update `AdjudicationService` references to `maxCoverage`
6. Update `PolicyStore.java` seed builder calls
7. Update `claim-agent-postman-collection.json`:
   - Policy responses: add `vehicle`, `effectiveDate`, rename `coverageTypes`→`coverageType`, `maxCoverage`→`limits`
   - Claims: rename `incidentDate`→`lossDate`, `location`→`lossLocation`; add `damagePhotos`
   - Fraud: rename `riskScore`→`score`, `flags`→`reasons`
   - Damage: rename `damageCategory`→`severity`; add `confidence`
   - Estimation: rename `damageCategory`→`severity` in request, `basePartsCost`→`partsCost` in response
   - Adjudication: rename `decision`→`outcome`; replace `rejectionReason` with `reasonCodes`; add `reviewer`

**Note:** This sub-task should run last — it finalises both code and the collection after all other renames are done.

**Relevant Context:**
- [`Policy.java`](src/main/java/com/ibm/claimagent/policy/Policy.java)
- [`PolicyResponse.java`](src/main/java/com/ibm/claimagent/policy/dto/PolicyResponse.java)
- [`PolicyService.java`](src/main/java/com/ibm/claimagent/policy/PolicyService.java)
- [`PolicyStore.java`](src/main/java/com/ibm/claimagent/policy/PolicyStore.java)
- [`AdjudicationRequest.java`](src/main/java/com/ibm/claimagent/adjudication/dto/AdjudicationRequest.java)
- [`AdjudicationService.java`](src/main/java/com/ibm/claimagent/adjudication/AdjudicationService.java)
- [`claim-agent-postman-collection.json`](claim-agent-postman-collection.json)

**Status:** [x] done

---

## Execution Order

Sub-tasks must be executed in this order due to dependencies:

```
Sub-Task 1 (Vehicle)
Sub-Task 2 (effectiveDate)
    ↓
Sub-Task 5 (Seed data — needs Vehicle + effectiveDate fields first)
    
Sub-Task 3 (Hard renames — independent)
Sub-Task 4 (Missing fields — independent)
Sub-Task 6 (coverageType rename — independent)
    ↓
Sub-Task 7 (maxCoverage rename + Postman update — last, after all renames done)
```

---

## Out of Scope (Phase 3)

The following items from the Phase 1 spec are intentionally deferred:

- **Postgres on IBM Cloud** — In-memory store is sufficient for Phase 2 agent wiring; DB migration is a Phase 3 concern
- **watsonx.data lakehouse mirroring** — Read-heavy analytical fields to be mirrored after persistent DB exists
- **Real watsonx.ai vision model** for damage assessment — Currently mocked; integration deferred to Phase 3
- **IBM Cloud IAM service-to-service auth** — Deferred until Code Engine deployment
