# Automated Credit Card Origination System

A backend Spring Boot REST API for automated credit card application intake, eligibility evaluation, and virtual card issuance.

---

## 1. Project Overview

The system automates the end-to-end credit card origination workflow in two modular parts:

- **Part 1 – Customer Application & Eligibility Module**: Accepts customer applications, validates input, prevents duplicate approved applications, evaluates eligibility rules, persists application records in PostgreSQL, and triggers virtual card issuance for approved applicants.
- **Part 2 – Virtual Card Management Module**: Issues virtual credit cards for approved applications, allocates card tier and credit limits, hashes 4-digit PINs with BCrypt, and manages card activation. *(Implemented separately by teammate; card issuance and activation are not implemented in Part 1.)*

---

## 2. Technology Stack

- **Java**: 17
- **Framework**: Spring Boot (4.2.0)
- **Web**: Spring Web (`spring-boot-starter-webmvc`)
- **Persistence**: Spring Data JPA & Hibernate
- **Database**: PostgreSQL (`credit_card_db`)
- **Validation**: Jakarta Bean Validation
- **API Documentation**: Springdoc OpenAPI / Swagger UI (`springdoc-openapi-starter-webmvc-ui`)
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Build Tool**: Maven (with Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Security (Part 2)**: BCrypt for PIN hashing

---

## 3. Project Architecture

The application follows a layered REST architecture:

1. **Controller Layer** (`controller`): Handles HTTP requests/responses and bean validation.
2. **Service Layer** (`service`): Contains business workflows (`ApplicationService`) and eligibility rules (`EligibilityService`).
3. **Integration Layer** (`integration`): Defines the shared contract (`CardIssuanceService`, `CardIssueResult`) connecting Part 1 to Part 2.
4. **Repository Layer** (`repository`): Spring Data JPA interfaces for PostgreSQL persistence.
5. **Entity / DTO / Enum / Exception Layers**: Domain models, request/response payloads, status enums, and centralized `@RestControllerAdvice` error handling.

---

## 4. Package Structure

Base package: `com.hackathon.creditcard`

```text
src/main/java/com/hackathon/creditcard/
├── CreditCardOriginationApplication.java
├── controller/
│   └── ApplicationController.java
├── service/
│   ├── ApplicationService.java
│   └── EligibilityService.java
├── repository/
│   └── ApplicationRepository.java
├── entity/
│   └── Application.java
├── dto/
│   ├── request/
│   │   └── ApplicationRequest.java
│   └── response/
│       └── ApplicationResponse.java
├── enums/
│   └── ApplicationStatus.java
├── exception/
│   ├── DuplicateApplicationException.java
│   └── GlobalExceptionHandler.java
└── integration/
    ├── CardIssuanceService.java
    └── CardIssueResult.java
```

---

## 5. Module Responsibilities

### Part 1 – Customer Application & Eligibility (This Module)
- Accept and validate customer application details.
- Reject duplicate applications when an `APPROVED` application already exists for the same `nationalId`.
- Evaluate eligibility based on credit score and annual income.
- Persist both `APPROVED` and `REJECTED` applications in PostgreSQL.
- Call `CardIssuanceService.issueCard(Application)` for `APPROVED` applications.

### Part 2 – Virtual Card Management (Teammate's Module)
> **Note:** Card generation, tier allocation, limit assignment, PIN hashing, and card activation are handled exclusively by Part 2.

- Implement `CardIssuanceService` in `CardService`.
- Generate unique 16-digit card numbers, 3-digit CVVs, and expiry dates.
- Allocate `STANDARD` or `PREMIUM` card tiers and credit limits.
- Associate virtual cards with approved `Application` entities.
- Validate 4-digit PINs, hash them with BCrypt, and handle card activation.

---

## 6. Eligibility Rules

Evaluated in `EligibilityService`:

| Condition | Rule | Rejection Message |
|---|---|---|
| Credit Score | Must be `>= 600` (valid range `300`–`850`) | `Credit score is below the minimum required score of 600.` |
| Annual Income | Must be `>= 20000` (must be `> 0`) | `Annual income is below the minimum required income of 20000.` |

- If **both** conditions pass → `APPROVED`.
- If **one** condition fails → `REJECTED` with that reason.
- If **both** conditions fail → `REJECTED` with both reasons combined.

---

## 7. API Endpoint & Behavior

### `POST /api/applications`

#### Example Request

```json
{
  "applicantName": "Rahul Sharma",
  "email": "rahul@example.com",
  "nationalId": "NATIONAL12345",
  "annualIncome": 55000,
  "creditScore": 720
}
```

#### Expected Responses

1. **Eligible Customer (`201 Created`)**:
   - Application is saved with status `APPROVED`.
   - `CardIssuanceService.issueCard(application)` is invoked.
   - Response includes application details and `cardDetails` (`CardIssueResult`).

2. **Ineligible Customer (`201 Created`)**:
   - Application is saved with status `REJECTED` and `rejectionReason`.
   - Card issuance is **not** invoked (`cardDetails` is `null`).
   - Returning `201 Created` reflects that the rejected application was validly created and persisted.

3. **Duplicate Approved Application (`409 Conflict`)**:
   - If the same `nationalId` already has an `APPROVED` application, no new record is created.
   - Returns HTTP `409 Conflict` with an error message.
   - Customers with only `REJECTED` applications are allowed to re-apply.

4. **Validation Failure (`400 Bad Request`)**:
   - Missing/blank fields, invalid email, income `<= 0`, or credit score outside `300`–`850`.
   - Returns HTTP `400 Bad Request` with field-level validation messages.

---

## 8. Integration Contract for Part 2 (Teammate)

Part 1 depends on `com.hackathon.creditcard.integration.CardIssuanceService`, **not** on a concrete `CardService` class.

Your `CardService` **must** implement this exact interface:

```java
package com.hackathon.creditcard.service;

import com.hackathon.creditcard.entity.Application;
import com.hackathon.creditcard.integration.CardIssuanceService;
import com.hackathon.creditcard.integration.CardIssueResult;
import org.springframework.stereotype.Service;

@Service
public class CardService implements CardIssuanceService {

    @Override
    public CardIssueResult issueCard(Application application) {
        // 1. Generate unique 16-digit card number, 3-digit CVV, expiry date
        // 2. Determine CardTier (STANDARD / PREMIUM) and credit limit
        // 3. Persist VirtualCard linked to the Application
        // 4. Return CardIssueResult with maskedCardNumber (never return CVV or PIN)
        return new CardIssueResult(cardId, maskedCardNumber, cardTier.name(), creditLimit, expiryDate);
    }
}
```

### `CardIssueResult` Fields
- `cardId` (`Long`)
- `maskedCardNumber` (`String`, e.g. `"XXXX-XXXX-XXXX-1234"`)
- `cardTier` (`String`, e.g. `"STANDARD"` or `"PREMIUM"`)
- `creditLimit` (`BigDecimal`)
- `expiryDate` (`LocalDate`)

> **Important:** Never expose full card number, CVV, PIN, or PIN hash in `CardIssueResult`.
> **Runtime Note:** Before Part 2's `CardService` bean is merged, Spring Boot will require a `CardIssuanceService` bean to start the full application context. Unit tests mock `CardIssuanceService` and run independently.

---

## 9. PostgreSQL Setup & Environment Variables

### Create the Database

Connect to PostgreSQL (`psql` or pgAdmin) and run:

```sql
CREATE DATABASE credit_card_db;
```

### Environment Variables

Configure credentials using environment variables instead of hardcoding secrets:

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/credit_card_db` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `postgres` | PostgreSQL username |
| `DB_PASSWORD` | *(empty)* | PostgreSQL password |

Example in Windows PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/credit_card_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
```

---

## 10. Running the Project & Tests

### Run Unit Tests

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

On macOS/Linux:

```bash
./mvnw test
```

### Run the Application

*(Requires PostgreSQL running and Part 2's `CardIssuanceService` bean integrated)*

```powershell
.\mvnw.cmd spring-boot:run
```

### Swagger / OpenAPI UI

Once running, access Swagger UI at:

- `http://localhost:8080/swagger-ui.html`

---

## 11. Git Branch Workflow

- `main`: Protected integration branch (do not commit directly to `main`).
- `feature/application-module`: Part 1 (Customer Application & Eligibility).
- `feature/card-module`: Part 2 (Virtual Card Management).

Standard workflow:

```bash
git checkout main
git pull origin main
git checkout -b feature/application-module
# make changes and run tests
git add .
git commit -m "feat: implement customer application module"
git push -u origin feature/application-module
```
