# Auto Claim Agent — Spring Boot Tool APIs Plan

## Top-Level Overview

Build a single Spring Boot application (port 8080) that bundles all 8 claim-agent
tool APIs into one deployable unit. A single ngrok tunnel exposes the app to
watsonx Orchestrate, which imports each capability as a tool via a single OpenAPI 3
spec. All data is held in-memory (Java Maps/Lists). No auth for this phase. The
damage-assess endpoint returns realistic mock JSON (real watsonx.ai call is a
later phase). Every response carries a `claimId` correlation ID for audit tracing.

### Architecture at a Glance

```
[watsonx Orchestrate Agent]
        |
  (OpenAPI tool import)
        |
  [ngrok tunnel]  →  localhost:8080
        |
  [claim-agent Spring Boot App]
   ├── policy/      GET /policies/{policyId}
   │                POST /policies/{policyId}/coverage-check
   ├── claims/      POST /claims/fnol
   │                GET  /claims/{claimId}
   │                POST /claims/{claimId}/documents
   ├── fraud/       POST /fraud/score
   │                GET  /claims/history/{customerId}
   ├── damage/      POST /damage/assess          (mock watsonx.ai)
   ├── estimation/  POST /estimate/calculate
   ├── adjudication/POST /adjudication/decide
   ├── payment/     POST /payments/initiate
   └── notification/POST /notifications/send
```

### Key Conventions
- All responses return structured JSON (no prose).
- All error responses use a standard `ErrorResponse` body with a machine-readable
  `errorCode` (e.g. `POLICY_NOT_FOUND`, `CLAIM_NOT_FOUND`).
- Every request/response is logged with a `claimId` correlation ID via a
  `CorrelationLoggingFilter`.
- Package root: `com.ibm.claimagent`
- Package per service domain: `policy`, `claims`, `fraud`, `damage`, `estimation`,
  `adjudication`, `payment`, `notification`, plus `common` for shared DTOs/filters.

---

## Sub-Task 1 — Project Scaffold & Common Infrastructure

**Intent**
Bootstrap the Spring Boot project with the correct dependencies and create the
shared infrastructure (error model, correlation logging filter, OpenAPI config)
that every subsequent sub-task depends on. Getting this right first ensures all
other sub-tasks are consistent.

**Expected Outcomes**
- `pom.xml` with Spring Boot 3.x, Spring Web, SpringDoc OpenAPI (springdoc-openapi-starter-webmvc-ui), Lombok, and Jackson.
- `ClaimAgentApplication.java` main class at `com.ibm.claimagent`.
- `application.properties` with `server.port=8080` and `springdoc.api-docs.path=/openapi.json`.
- `common/ErrorResponse.java` — standard error DTO with fields: `errorCode` (String), `message` (String), `claimId` (String, nullable).
- `common/CorrelationLoggingFilter.java` — a `OncePerRequestFilter` that reads or generates a `X-Claim-Id` header, stores it in MDC, and logs `[claimId] METHOD /path → status` on response.
- `common/GlobalExceptionHandler.java` — `@RestControllerAdvice` that maps known runtime exceptions (e.g. `ResourceNotFoundException`) to `ErrorResponse` with appropriate HTTP status.
- `OpenApiConfig.java` — SpringDoc bean that sets the API title to "Claim Agent Tool APIs" and version "1.0.0".
- Application starts successfully on port 8080; `/openapi.json` returns a valid OpenAPI 3 document; `/swagger-ui.html` is accessible.

**Todo List**
1. Create `pom.xml` at project root with Spring Boot parent 3.3.x, dependencies: spring-boot-starter-web, springdoc-openapi-starter-webmvc-ui 2.x, lombok, jackson-databind (transitive).
2. Create `src/main/java/com/ibm/claimagent/ClaimAgentApplication.java`.
3. Create `src/main/resources/application.properties`.
4. Create `src/main/java/com/ibm/claimagent/common/ErrorResponse.java`.
5. Create `src/main/java/com/ibm/claimagent/common/ResourceNotFoundException.java` (runtime exception carrying `errorCode` + `message` + optional `claimId`).
6. Create `src/main/java/com/ibm/claimagent/common/CorrelationLoggingFilter.java`.
7. Create `src/main/java/com/ibm/claimagent/common/GlobalExceptionHandler.java`.
8. Create `src/main/java/com/ibm/claimagent/config/OpenApiConfig.java`.

**Relevant Context**
- SpringDoc OpenAPI artifact: `org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0`
- MDC key for correlation: `claimId`
- `X-Claim-Id` HTTP header carries the correlation ID inbound; same header echoed on response.

**Status** — `[ ] pending`

---

## Sub-Task 2 — Policy Service

**Intent**
Implement the policy domain endpoints. These are the first tool the agent calls to
validate coverage before processing a claim.

**Expected Outcomes**
- `GET /policies/{policyId}` returns a `PolicyResponse` with fields: `policyId`, `customerId`, `holderName`, `status` (ACTIVE/EXPIRED/CANCELLED), `coverageTypes` (list), `deductible`, `maxCoverage`, `expiryDate`.
- `POST /policies/{policyId}/coverage-check` accepts `CoverageCheckRequest` (`incidentType`, `estimatedAmount`) and returns `CoverageCheckResponse` (`covered` boolean, `deductible`, `coveredAmount`, `reason`).
- Returns `POLICY_NOT_FOUND` (404) when policyId doesn't exist.
- Returns `POLICY_EXPIRED` (422) when coverage check is run on an expired policy.
- In-memory store pre-seeded with at least 3 realistic demo policies.

**Todo List**
1. Create `policy/dto/PolicyResponse.java` and `policy/dto/CoverageCheckRequest.java` and `policy/dto/CoverageCheckResponse.java`.
2. Create `policy/PolicyStore.java` — `@Component` holding a `Map<String, Policy>` seeded with demo data.
3. Create `policy/PolicyService.java` — business logic for lookup and coverage-check.
4. Create `policy/PolicyController.java` — `@RestController` with `@RequestMapping("/policies")`.

**Relevant Context**
- `ResourceNotFoundException` from Sub-Task 1 handles `POLICY_NOT_FOUND`.
- Add a separate `PolicyExpiredException` for `POLICY_EXPIRED` (422 status) handled in `GlobalExceptionHandler`.
- Demo seed data: policy `POL-001` (ACTIVE), `POL-002` (ACTIVE, different coverage), `POL-003` (EXPIRED).

**Status** — `[ ] pending`

---

## Sub-Task 3 — Claims Service (FNOL + Document Upload)

**Intent**
Implement First Notice of Loss (FNOL) submission and claim lifecycle endpoints.
This is the core entry point when an insured reports an incident.

**Expected Outcomes**
- `POST /claims/fnol` accepts `FnolRequest` (`policyId`, `customerId`, `incidentType`, `incidentDate`, `description`, `location`) and returns `FnolResponse` (`claimId` [auto-generated UUID], `status` = "SUBMITTED", `message`).
- `GET /claims/{claimId}` returns `ClaimResponse` with all claim fields including `status`, `documents` list, `createdAt`.
- `POST /claims/{claimId}/documents` accepts `DocumentRequest` (`documentType`, `fileUrl`, `description`) and returns `DocumentResponse` (`documentId`, `claimId`, `status` = "RECEIVED").
- Returns `CLAIM_NOT_FOUND` (404) when claimId doesn't exist.
- `claimId` from FNOL response is the correlation ID used by all downstream services.

**Todo List**
1. Create DTOs: `claims/dto/FnolRequest.java`, `FnolResponse.java`, `ClaimResponse.java`, `DocumentRequest.java`, `DocumentResponse.java`.
2. Create `claims/ClaimStore.java` — `@Component` holding `Map<String, Claim>` and `Map<String, List<Document>>`.
3. Create `claims/ClaimsService.java` — logic for FNOL creation (generate UUID claimId), retrieval, and document attachment.
4. Create `claims/ClaimsController.java` — `@RestController` with `@RequestMapping("/claims")`.

**Relevant Context**
- FNOL auto-generates `claimId = UUID.randomUUID().toString()`.
- `claimId` must be logged via MDC correlation filter on every subsequent call.
- Claim statuses: SUBMITTED → UNDER_REVIEW → APPROVED / REJECTED.

**Status** — `[ ] pending`

---

## Sub-Task 4 — Fraud Service

**Intent**
Provide the agent with a fraud risk score and customer claim history so it can
decide whether to flag a claim for manual review.

**Expected Outcomes**
- `POST /fraud/score` accepts `FraudScoreRequest` (`claimId`, `customerId`, `incidentType`, `claimedAmount`, `incidentDate`) and returns `FraudScoreResponse` (`claimId`, `riskScore` 0.0–1.0, `riskLevel` LOW/MEDIUM/HIGH, `flags` list of strings, `recommendation`).
- `GET /claims/history/{customerId}` returns `ClaimHistoryResponse` (`customerId`, `totalClaims`, `claimsLast12Months`, `previousClaims` list with basic claim summaries).
- Risk score is computed by a simple deterministic rule-engine (e.g. high amount + recent history → HIGH).

**Todo List**
1. Create DTOs: `fraud/dto/FraudScoreRequest.java`, `FraudScoreResponse.java`, `ClaimHistoryResponse.java`, `ClaimSummary.java`.
2. Create `fraud/FraudRuleEngine.java` — pure logic class (no Spring annotation needed, or `@Component`) applying rules to produce a score and flags.
3. Create `fraud/FraudService.java` — orchestrates rule engine + history lookup.
4. Create `fraud/FraudController.java` — `@RestController` with mixed mappings (`/fraud` and `/claims/history`).

**Relevant Context**
- Fraud history is seeded in-memory for a few demo customerIds.
- Rule examples: claimed amount > 50,000 → +0.4 score; claims in last 12 months > 2 → +0.3; duplicate incident type in history → flag "DUPLICATE_INCIDENT_TYPE".
- `GET /claims/history/{customerId}` is mounted at `/claims/history/{customerId}`, not under `/fraud`.

**Status** — `[ ] pending`

---

## Sub-Task 5 — Damage Assessment Service (Mocked)

**Intent**
Provide a structured damage assessment result. The actual watsonx.ai vision model
call is stubbed — realistic mock data is returned based on `vehicleType` and
`damageType`. The interface is designed so that the real AI call can be wired in
later by swapping the mock in `DamageAssessmentService`.

**Expected Outcomes**
- `POST /damage/assess` accepts `DamageAssessRequest` (`claimId`, `vehicleType`, `damageType`, `imageUrl` optional) and returns `DamageAssessResponse` (`claimId`, `damageCategory` MINOR/MODERATE/SEVERE/TOTAL_LOSS, `affectedParts` list, `repairFeasible` boolean, `estimatedRepairCost`, `assessmentNotes`, `modelUsed` = "mock-v1").
- Response is deterministic based on `damageType` so the agent can reason consistently in demos.

**Todo List**
1. Create DTOs: `damage/dto/DamageAssessRequest.java`, `DamageAssessResponse.java`.
2. Create `damage/DamageAssessmentService.java` — switch/map on `damageType` to return pre-defined realistic `DamageAssessResponse` objects. Include a `// TODO: replace with watsonx.ai vision model call` comment block showing the intended future integration point.
3. Create `damage/DamageController.java` — `@RestController` at `/damage`.

**Relevant Context**
- `damageType` values to mock: FRONT_COLLISION, REAR_COLLISION, SIDE_IMPACT, HAIL, FLOOD, THEFT, FIRE.
- Each mock response should have realistic `estimatedRepairCost` ranges and `affectedParts`.

**Status** — `[ ] pending`

---

## Sub-Task 6 — Estimation Service

**Intent**
Calculate a final repair/replacement cost estimate combining damage assessment
output with labor, parts, and regional cost factors. This gives the adjudicator
a single authoritative cost figure.

**Expected Outcomes**
- `POST /estimate/calculate` accepts `EstimateRequest` (`claimId`, `damageCategory`, `affectedParts` list, `vehicleYear`, `vehicleMake`, `vehicleModel`, `region`) and returns `EstimateResponse` (`claimId`, `basePartsCost`, `laborCost`, `regionalAdjustmentFactor`, `totalEstimate`, `currency` = "USD", `estimateId`).
- Calculation uses simple deterministic rules (parts cost by category + parts count × labor rate × regional factor).

**Todo List**
1. Create DTOs: `estimation/dto/EstimateRequest.java`, `EstimateResponse.java`.
2. Create `estimation/EstimationService.java` — rule-based cost calculator.
3. Create `estimation/EstimationController.java` — `@RestController` at `/estimate`.

**Relevant Context**
- Base costs by damage category: MINOR=500, MODERATE=3000, SEVERE=10000, TOTAL_LOSS=25000.
- Labor rate: $120/hr, estimated hours per category: MINOR=4, MODERATE=20, SEVERE=60, TOTAL_LOSS=0.
- Regional adjustment factors: NORTHEAST=1.15, SOUTHEAST=0.95, MIDWEST=1.0, WEST=1.2.
- `estimateId` = `"EST-" + UUID`.

**Status** — `[ ] pending`

---

## Sub-Task 7 — Adjudication Service

**Intent**
Make the final claim approve/reject/escalate decision based on all upstream
outputs (coverage check, fraud score, damage assessment, estimate). This is the
decision endpoint the agent calls after gathering all evidence.

**Expected Outcomes**
- `POST /adjudication/decide` accepts `AdjudicationRequest` (`claimId`, `policyId`, `covered` boolean, `fraudRiskLevel`, `damageCategory`, `totalEstimate`, `maxCoverage`, `deductible`) and returns `AdjudicationResponse` (`claimId`, `decision` APPROVED/REJECTED/ESCALATED, `approvedAmount`, `rejectionReason` nullable, `notes`, `decidedAt`).
- Decision rules: NOT covered → REJECTED(POLICY_NOT_COVERED); HIGH fraud → ESCALATED; estimate > maxCoverage → APPROVED at maxCoverage; else APPROVED at (estimate − deductible).

**Todo List**
1. Create DTOs: `adjudication/dto/AdjudicationRequest.java`, `AdjudicationResponse.java`.
2. Create `adjudication/AdjudicationService.java` — decision rule engine.
3. Create `adjudication/AdjudicationController.java` — `@RestController` at `/adjudication`.

**Relevant Context**
- `approvedAmount` = 0 when REJECTED, capped at `maxCoverage` when over limit.
- `decidedAt` = ISO-8601 timestamp string.

**Status** — `[ ] pending`

---

## Sub-Task 8 — Payment Service

**Intent**
Initiate payment disbursement for an approved claim. The agent calls this only
after adjudication returns APPROVED.

**Expected Outcomes**
- `POST /payments/initiate` accepts `PaymentRequest` (`claimId`, `customerId`, `approvedAmount`, `paymentMethod` BANK_TRANSFER/CHECK/DIGITAL_WALLET, `accountDetails` object) and returns `PaymentResponse` (`claimId`, `paymentId`, `status` INITIATED/FAILED, `amount`, `paymentMethod`, `estimatedArrival`, `transactionRef`).
- In-memory payment store records initiated payments.
- Returns `INVALID_AMOUNT` (422) if `approvedAmount <= 0`.

**Todo List**
1. Create DTOs: `payment/dto/PaymentRequest.java`, `PaymentResponse.java`, `AccountDetails.java`.
2. Create `payment/PaymentStore.java` — in-memory log of payments.
3. Create `payment/PaymentService.java` — generates `paymentId`, `transactionRef`, sets `estimatedArrival` = now + 3 business days.
4. Create `payment/PaymentController.java` — `@RestController` at `/payments`.

**Relevant Context**
- `paymentId` = `"PAY-" + UUID`.
- `transactionRef` = `"TXN-" + System.currentTimeMillis()`.

**Status** — `[ ] pending`

---

## Sub-Task 9 — Notification Service

**Intent**
Send a structured notification to the policyholder after a key claim event
(submission, approval, rejection, payment). The agent calls this as a final step
in each workflow branch.

**Expected Outcomes**
- `POST /notifications/send` accepts `NotificationRequest` (`claimId`, `customerId`, `channel` EMAIL/SMS/PUSH, `eventType` CLAIM_SUBMITTED/CLAIM_APPROVED/CLAIM_REJECTED/PAYMENT_INITIATED, `recipientContact`, `additionalData` map) and returns `NotificationResponse` (`notificationId`, `claimId`, `status` SENT/FAILED, `channel`, `sentAt`, `message`).
- Notification is logged (not actually sent) with a clear log line: `NOTIFICATION SENT | claimId={} | channel={} | event={}`.

**Todo List**
1. Create DTOs: `notification/dto/NotificationRequest.java`, `NotificationResponse.java`.
2. Create `notification/NotificationService.java` — builds a human-readable `message` from `eventType` + `additionalData`, logs it, records in-memory.
3. Create `notification/NotificationController.java` — `@RestController` at `/notifications`.

**Relevant Context**
- `notificationId` = `"NOTIF-" + UUID`.
- Message templates per eventType: e.g. CLAIM_APPROVED → "Your claim {claimId} has been approved for ${approvedAmount}."

**Status** — `[ ] pending`

---

## Sub-Task 10 — OpenAPI Spec Validation & Smoke Test Guide

**Intent**
Verify the complete OpenAPI 3 document generated by SpringDoc is correct and
ready for import into watsonx Orchestrate. Provide a smoke-test guide listing
all curl commands to validate each endpoint end-to-end in a logical claim flow.

**Expected Outcomes**
- `GET /openapi.json` returns a valid OpenAPI 3.0 document listing all 14 endpoints across 8 tags.
- `GET /swagger-ui.html` renders the full UI with all endpoints.
- A `SMOKE_TEST.md` file at project root with ordered curl commands that walk through a full claim lifecycle: policy lookup → coverage check → FNOL → fraud score → damage assess → estimate → adjudicate → payment → notification.
- Each curl command shows the expected response shape as a comment.

**Todo List**
1. Start the application and confirm `/openapi.json` lists all 14 paths.
2. Verify each controller has `@Tag(name = "...")` annotation matching the service name for clean Orchestrate tool naming.
3. Verify all request/response DTOs have `@Schema` descriptions on key fields.
4. Write `SMOKE_TEST.md` with ordered curl commands for the full happy-path claim flow.
5. Write a brief note in `SMOKE_TEST.md` on how to import `/openapi.json` into watsonx Orchestrate as a tool.

**Relevant Context**
- watsonx Orchestrate requires `operationId` on every path for tool naming — confirm SpringDoc generates them.
- The ngrok URL replaces `http://localhost:8080` when importing into Orchestrate.

**Status** — `[ ] pending`

---

## Implementation Notes

- All controllers use `@Operation(summary = "...")` and `@ApiResponse` annotations for rich OpenAPI output.
- All DTOs use Lombok `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`.
- Error codes are uppercase snake-case strings: `POLICY_NOT_FOUND`, `CLAIM_NOT_FOUND`, `INVALID_AMOUNT`, etc.
- The `X-Claim-Id` header is echoed on all responses via `CorrelationLoggingFilter`.
- Future: replace mock damage service with `ibm-watsonx-ai` Java client; add `X-API-Key` filter; containerize with `Dockerfile`; deploy to IBM Code Engine.

