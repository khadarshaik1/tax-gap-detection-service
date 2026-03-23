# Tax Gap Detection & Compliance Validation Service

## Overview
This is a Spring Boot application designed for tax auditors to verify financial transactions, detect tax gaps, and validate compliance using a configurable rule engine.

## Features
- **Batch Ingestion**: Upload multiple transactions via REST API.
- **Tax Gap Engine**: Automatic calculation of `expectedTax`, `taxGap`, and `complianceStatus`.
- **Configurable Rule Engine**: Database-driven rules (High-Value, Refund, GST Slab).
- **Audit Trail**: Every ingestion, calculation, and rule execution is logged.
- **Reporting**: Efficient summary reports for customers and exceptions.
- **Security**: Basic Authentication with pre-filled admin credentials.

## Prerequisite
- Java 17
- MySQL
- Maven

## Setup Instructions

### 1. Database Setup
Create a database named `tax_compliance_poc`. Update `src/main/resources/application.properties` with your credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tax_compliance_poc
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

### 3. Authentication
The application uses **Basic Auth**.
- **Username**: `admin`
- **Password**: `admin123`

## Sample API Calls (Postman/cURL)

### A. Upload Transactions
**POST** `/api/v1/transactions/upload`
```json
[
  {
    "transactionId": "TXN-001",
    "date": "2024-03-23",
    "customerId": "CUST-101",
    "amount": 15000,
    "taxRate": 0.18,
    "reportedTax": 2500,
    "transactionType": "SALE"
  },
  {
    "transactionId": "TXN-002",
    "date": "2024-03-23",
    "customerId": "CUST-102",
    "amount": 500,
    "taxRate": 0.05,
    "reportedTax": 25,
    "transactionType": "SALE"
  }
]
```

### B. Get Exceptions
**GET** `/api/v1/exceptions?severity=HIGH`

### C. Get Customer Summary Report
**GET** `/api/v1/reports/customer-summary`

## Architecture Explanation
- **Layered Architecture**: Clean separation between Controllers, Services, Repositories, and Entities.
- **Strategy Pattern (Rules)**: The Rule Engine uses a strategy-based approach where each rule is a separate component fetched dynamically from the database configuration.
- **Audit Logging**: Implemented via a separate entity to maintain a immutable trail of system decisions.
- **Efficient Aggregation**: Reporting uses native-feel JPQL queries to perform aggregations on the database side for better performance.
