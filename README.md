# UIDAI Sandbox - Backend Developer Assignment

Complete Spring Boot project for the Fraud Risk Scoring Pipeline.

## Features Implemented

### Part 1: Ingestion API
- `POST /api/v1/risk-score/initiate`
- Bearer token validation with `write:risk_test` scope
- Aadhaar masking (`XXXX-XXXX-1234`)
- Saves as PENDING and publishes to mock Kafka
- Returns 202 Accepted

### Part 2: Background Worker
- Consumes from mock Kafka topic
- Generates random risk score (1-100)
- Idempotent: updates to COMPLETED only once
- Non-blocking retries with exponential backoff on callback failure (503)

### Part 3: Audit API
- `GET /api/v1/risk-score/audit/{transaction_id}`
- IDOR prevention: partner can only access their own transactions
- Optimized query using composite index on `(partner_id, transaction_id)`

## How to Run in IntelliJ IDEA

1. Open IntelliJ → File → Open → select the `uidai-risk-sandbox` folder
2. Wait for Maven to download dependencies
3. Right-click `RiskSandboxApplication.java` → Run
4. Open browser: http://localhost:8080
5. Use the sample UI to test the flow

**Demo Token:** `demo-token-with-write:risk_test`

## Running Tests

```bash
mvn test
```

Or in IntelliJ: right-click the `src/test/java` folder → Run All Tests.

### Test Coverage
- `AadhaarMaskerTest` – masking logic and validation
- `RiskIngestionServiceTest` – PENDING save + after-commit Kafka publish
- `AuditServiceTest` – IDOR protection (partner isolation)
- `RiskEvaluationWorkerTest` – idempotency and status update
- `RiskControllerTest` – 202 response and audit endpoint

## Database
- H2 in-memory database
- Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:riskdb`
  - User: `sa` / Password: (empty)

## Project Structure
```
src/main/java/com/uidai/risk/
├── config/          # Security configuration
├── controller/      # REST controllers
├── service/         # Business logic + Worker
├── model/           # Entities & DTOs
├── kafka/           # Mock Kafka
├── security/        # Token filter
├── util/            # Aadhaar masking
└── repository/      # JPA repository
```
