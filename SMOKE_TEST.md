# Claim Agent — Smoke Test Guide

End-to-end curl commands for the full happy-path claim lifecycle.  
Run them **in order** — each step uses the `claimId` from FNOL (Step 3).

---

## Prerequisites

```powershell
# Start the Spring Boot app
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"
$mvn = "$env:USERPROFILE\tools\apache-maven-3.9.6\bin\mvn.cmd"
& $mvn spring-boot:run
```

App starts on **http://localhost:8080**  
Swagger UI: http://localhost:8080/swagger-ui.html  
OpenAPI JSON: http://localhost:8080/openapi.json

---

## Step 1 — Get Policy Details

```bash
curl -s http://localhost:8080/policies/POL-001 | jq .
```

**Expected response:**
```json
{
  "policyId": "POL-001",
  "customerId": "CUST-001",
  "holderName": "Jane Doe",
  "status": "ACTIVE",
  "coverageTypes": ["COLLISION", "HAIL", "FLOOD", "FIRE", "THEFT"],
  "deductible": 500.0,
  "maxCoverage": 50000.0,
  "expiryDate": "2026-06-30"
}
```

---

## Step 2 — Check Coverage

```bash
curl -s -X POST http://localhost:8080/policies/POL-001/coverage-check \
  -H "Content-Type: application/json" \
  -d '{"incidentType": "COLLISION", "estimatedAmount": 8500.00}' | jq .
```

**Expected response:**
```json
{
  "covered": true,
  "deductible": 500.0,
  "coveredAmount": 8000.0,
  "reason": "COLLISION is covered under policy POL-001 up to $50000.0"
}
```

---

## Step 3 — Submit FNOL (creates claimId)

```bash
curl -s -X POST http://localhost:8080/claims/fnol \
  -H "Content-Type: application/json" \
  -d '{
    "policyId": "POL-001",
    "customerId": "CUST-001",
    "incidentType": "COLLISION",
    "incidentDate": "2025-01-15",
    "description": "Front-end collision at intersection of Main St and Elm Ave",
    "location": "123 Main St, Boston, MA"
  }' | jq .
```

**Expected response:**
```json
{
  "claimId": "<UUID>",
  "status": "SUBMITTED",
  "message": "Claim submitted successfully. Your claim ID is <UUID>"
}
```

> **Save the `claimId`** from this response — replace `<CLAIM_ID>` in all steps below.

---

## Step 4 — Upload a Document

```bash
curl -s -X POST http://localhost:8080/claims/<CLAIM_ID>/documents \
  -H "Content-Type: application/json" \
  -d '{
    "documentType": "POLICE_REPORT",
    "fileUrl": "https://storage.example.com/docs/police-report-001.pdf",
    "description": "Police report from incident on 2025-01-15"
  }' | jq .
```

**Expected response:**
```json
{
  "documentId": "DOC-XXXXXXXX",
  "claimId": "<CLAIM_ID>",
  "documentType": "POLICE_REPORT",
  "status": "RECEIVED"
}
```

---

## Step 5 — Get Claim Status

```bash
curl -s http://localhost:8080/claims/<CLAIM_ID> | jq .
```

**Expected response:** Full claim record with the document from Step 4 in the `documents` array.

---

## Step 6 — Score Fraud Risk

```bash
curl -s -X POST http://localhost:8080/fraud/score \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "<CLAIM_ID>",
    "customerId": "CUST-001",
    "incidentType": "COLLISION",
    "claimedAmount": 8500.00,
    "incidentDate": "2025-01-15"
  }' | jq .
```

**Expected response (CUST-001 has low history):**
```json
{
  "claimId": "<CLAIM_ID>",
  "riskScore": 0.0,
  "riskLevel": "LOW",
  "flags": [],
  "recommendation": "Proceed with standard automated review"
}
```

---

## Step 7 — Get Customer Claim History

```bash
curl -s http://localhost:8080/claims/history/CUST-001 | jq .
```

**Expected response:**
```json
{
  "customerId": "CUST-001",
  "totalClaims": 1,
  "claimsLast12Months": 0,
  "previousClaims": [...]
}
```

---

## Step 8 — Assess Damage

```bash
curl -s -X POST http://localhost:8080/damage/assess \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "<CLAIM_ID>",
    "vehicleType": "SEDAN",
    "damageType": "FRONT_COLLISION",
    "imageUrl": "https://storage.example.com/claims/img-001.jpg"
  }' | jq .
```

**Expected response:**
```json
{
  "claimId": "<CLAIM_ID>",
  "damageCategory": "MODERATE",
  "affectedParts": ["FRONT_BUMPER", "HOOD", "RADIATOR", "HEADLIGHTS"],
  "repairFeasible": true,
  "estimatedRepairCost": 4800.0,
  "assessmentNotes": "Front-end collision with airbag deployment...",
  "modelUsed": "mock-v1"
}
```

---

## Step 9 — Calculate Repair Estimate

```bash
curl -s -X POST http://localhost:8080/estimate/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "<CLAIM_ID>",
    "damageCategory": "MODERATE",
    "affectedParts": ["FRONT_BUMPER", "HOOD", "RADIATOR", "HEADLIGHTS"],
    "vehicleYear": 2022,
    "vehicleMake": "Toyota",
    "vehicleModel": "Camry",
    "region": "NORTHEAST"
  }' | jq .
```

**Expected response:**
```json
{
  "claimId": "<CLAIM_ID>",
  "estimateId": "EST-XXXXXXXX",
  "basePartsCost": 3000.0,
  "laborCost": 2400.0,
  "regionalAdjustmentFactor": 1.15,
  "totalEstimate": 6210.0,
  "currency": "USD"
}
```

---

## Step 10 — Adjudicate the Claim

```bash
curl -s -X POST http://localhost:8080/adjudication/decide \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "<CLAIM_ID>",
    "policyId": "POL-001",
    "covered": true,
    "fraudRiskLevel": "LOW",
    "damageCategory": "MODERATE",
    "totalEstimate": 6210.00,
    "maxCoverage": 50000.00,
    "deductible": 500.00
  }' | jq .
```

**Expected response:**
```json
{
  "claimId": "<CLAIM_ID>",
  "decision": "APPROVED",
  "approvedAmount": 5710.0,
  "rejectionReason": null,
  "notes": "Claim approved. Deductible of $500.0 applied.",
  "decidedAt": "2025-01-15T14:32:00Z"
}
```

---

## Step 11 — Initiate Payment

```bash
curl -s -X POST http://localhost:8080/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "<CLAIM_ID>",
    "customerId": "CUST-001",
    "approvedAmount": 5710.00,
    "paymentMethod": "BANK_TRANSFER",
    "accountDetails": {"bankName": "Chase", "accountNumber": "****1234", "routingNumber": "021000021"}
  }' | jq .
```

**Expected response:**
```json
{
  "claimId": "<CLAIM_ID>",
  "paymentId": "PAY-XXXXXXXX",
  "status": "INITIATED",
  "amount": 5710.0,
  "paymentMethod": "BANK_TRANSFER",
  "estimatedArrival": "2025-01-18",
  "transactionRef": "TXN-1705329123456"
}
```

---

## Step 12 — Send Notification

```bash
curl -s -X POST http://localhost:8080/notifications/send \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "<CLAIM_ID>",
    "customerId": "CUST-001",
    "channel": "EMAIL",
    "eventType": "CLAIM_APPROVED",
    "recipientContact": "jane.doe@example.com",
    "additionalData": {
      "approvedAmount": "5710.00",
      "paymentMethod": "BANK_TRANSFER",
      "estimatedArrival": "2025-01-18"
    }
  }' | jq .
```

**Expected response:**
```json
{
  "notificationId": "NOTIF-XXXXXXXX",
  "claimId": "<CLAIM_ID>",
  "status": "SENT",
  "channel": "EMAIL",
  "message": "Great news! Your claim <CLAIM_ID> has been approved for $5710.00. Payment will be processed via BANK_TRANSFER..."
}
```

---

## Unhappy Path Tests

### Expired Policy (422)
```bash
curl -s -X POST http://localhost:8080/policies/POL-003/coverage-check \
  -H "Content-Type: application/json" \
  -d '{"incidentType": "COLLISION", "estimatedAmount": 5000}' | jq .
# Expected: {"errorCode": "POLICY_EXPIRED", "message": "Policy POL-003 has expired..."}
```

### Policy Not Found (404)
```bash
curl -s http://localhost:8080/policies/POL-999 | jq .
# Expected: {"errorCode": "POLICY_NOT_FOUND", "message": "Policy POL-999 was not found"}
```

### High Fraud Risk → ESCALATED
```bash
# CUST-002 has 3 claims in last 12 months → HIGH risk
curl -s -X POST http://localhost:8080/fraud/score \
  -H "Content-Type: application/json" \
  -d '{"claimId": "<CLAIM_ID>", "customerId": "CUST-002", "incidentType": "COLLISION", "claimedAmount": 55000, "incidentDate": "2025-01-15"}' | jq .
# Expected: {"riskLevel": "HIGH", "riskScore": 0.85, "flags": ["VERY_HIGH_CLAIM_AMOUNT", "MULTIPLE_RECENT_CLAIMS", "DUPLICATE_INCIDENT_TYPE"]}

curl -s -X POST http://localhost:8080/adjudication/decide \
  -H "Content-Type: application/json" \
  -d '{"claimId": "<CLAIM_ID>", "policyId": "POL-001", "covered": true, "fraudRiskLevel": "HIGH", "damageCategory": "SEVERE", "totalEstimate": 55000, "maxCoverage": 50000, "deductible": 500}' | jq .
# Expected: {"decision": "ESCALATED", "approvedAmount": 0.0, "notes": "Claim flagged HIGH fraud risk..."}
```

---

## Importing into watsonx Orchestrate

1. Start the app locally: `mvn spring-boot:run`
2. Start ngrok: `ngrok http 8080`
3. Copy the ngrok HTTPS URL (e.g. `https://abc123.ngrok-free.app`)
4. In watsonx Orchestrate → **Skills & Apps** → **Add skill** → **Import from URL**
5. Enter: `https://abc123.ngrok-free.app/openapi.json`
6. Orchestrate will list all 14 operations as importable tools
7. Select all → **Add skills**
8. Each tool will be named by its `operationId` (e.g. `getPolicy`, `submitFnol`, `assessDamage`)
9. In your agent flow, wire the tools in the order shown above for the happy-path claim workflow

> **Tip:** Add `X-Claim-Id` as a passthrough header in your Orchestrate skill config so the  
> correlation ID flows through the entire agent trace — invaluable for the governance audit trail.
