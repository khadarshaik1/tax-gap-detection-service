# Architecture & Design Document: Tax Compliance Service

## 1. Technical Stack
- **Framework**: Spring Boot 3.2.4
- **Language**: Java 17
- **Persistence**: Spring Data JPA / Hibernate
- **Database**: PostgreSQL (Relational)
- **Security**: Spring Security (Basic Authentication)
- **Build Tool**: Maven
- **Utilities**: Lombok, Jackson

## 2. Database Schema Diagram (ERD)

```mermaid
erDiagram
    USERS {
        Long id PK
        String username UK
        String password
        Boolean enabled
    }
    TRANSACTIONS {
        Long id PK
        String transactionId UK
        LocalDate date
        String customerId
        BigDecimal amount
        BigDecimal taxRate
        BigDecimal reportedTax
        String transactionType
        String validationStatus
        String failureReasons
        BigDecimal expectedTax
        BigDecimal taxGap
        String complianceStatus
    }
    RULES {
        Long id PK
        String ruleName
        Boolean enabled
        String configJson
    }
    EXCEPTIONS {
        Long id PK
        String transactionId
        String customerId
        String ruleName
        String severity
        String message
        LocalDateTime timestamp
    }
    AUDIT_LOGS {
        Long id PK
        String eventType
        String transactionId
        LocalDateTime timestamp
        String detailJson
    }
```

## 3. Core Components

### 2.1 Transaction Ingestion
Transactions are received in batches. Each transaction undergoes:
1. **Validation**: Check for mandatory fields and positive amounts.
2. **Persistence**: Saved with a `SUCCESS` or `FAILURE` status.
3. **Audit**: An ingestion event is recorded.

### 2.2 Tax Calculation Engine
Calculates the numerical gap between what was reported and what was expected based on the `taxRate`.
- `expectedTax = amount * taxRate`
- `taxGap = expectedTax - reportedTax`
- Compliance status is derived from the gap magnitude.

### 2.3 Rule Engine (Strategy Pattern)
The Rule Engine is designed for extensibility:
- **Rule Definitions**: Stored in the `rules` table with JSON configurations.
- **Rule Execution**: The engine fetches all enabled rules and maps them to their corresponding Java implementation (bean).
- **Rules implemented**:
    - `HighValueTransactionRule`: Threshold-based check.
    - `RefundValidationRule`: Business logic for refund consistency.
    - `GstSlabViolationRule`: Multi-slab tax rate validation.

### 2.4 Exception Management & Audit Trail
- **Exceptions**: Any rule violation creates an `ExceptionRecord`.
- **Audit Logs**: Every state-changing operation (Ingestion, Tax Calc, Rule Ejec) logs an `AuditLog` for traceability.

## 3. Database Schema Overview
- `users`: Credentials and roles.
- `transactions`: Core financial data and calculated gaps.
- `rules`: Configurable business rules.
- `exceptions`: Rule violation records.
- `audit_logs`: System-wide event history.

## 4. Design Decisions
- **Basic Auth**: Chosen for its simplicity and robustness for a POC environment.
- **JSON for Rule Config**: Allows changing rule thresholds (e.g., GST slabs) without code changes.
- **JPQL Aggregations**: Ensures reports run efficiently on the database rather than loading all data into memory.
