# Banking Management System

A secure, transactional banking backend built with Spring Boot, featuring JWT authentication with RSA signing, role-based authorization, and atomic money transfers.

## Overview

This project simulates core banking operations — account management, deposits, withdrawals, and inter-account transfers — with production-grade concerns baked in: stateless JWT authentication, role-based access control, transactional integrity, and proper exception handling.

## Features

- **JWT Authentication (RSA-signed)** — Stateless auth using asymmetric key signing (RS256), not a shared secret. Tokens are signed with a private key and verified with a public key, following the same pattern used by OAuth2 providers like Google and Facebook.
- **Role-Based Authorization** — Two roles, `USER` and `ADMIN`, enforced declaratively via `@PreAuthorize`. Account creation and admin-level operations are gated; users can only access their own data, admins can view (but not transact on) any account.
- **Atomic Money Transfers** — `@Transactional` ensures debit and credit operations either both succeed or both roll back. No partial transfers, no inconsistent balances on failure.
- **Custom Exception Handling** — A dedicated exception hierarchy (`AccountNotFoundException`, `InsufficientBalanceException`, `UnauthorizedAccessException`, `EmailAlreadyExistsException`) mapped to correct HTTP status codes via a global exception handler.
- **Pagination** — Transaction history is paginated and sorted by most recent first, avoiding unbounded result sets.
- **Structured Logging** — Key operations (registration, login, transfers, authorization failures) are logged via SLF4J for traceability.
- **API Documentation** — Fully documented via Swagger/OpenAPI, including a configured Bearer token authorization flow for testing secured endpoints directly from the docs UI.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17+ |
| Framework | Spring Boot |
| Security | Spring Security, OAuth2 Resource Server, Nimbus JOSE+JWT |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Build Tool | Maven |
| Utilities | Lombok |

## Architecture

```
Controller  →  Service  →  Repository  →  Database
     ↓             ↓
DTOs only    Business logic +
(no entity   transaction boundaries
 leakage)    + authorization checks
```

- **Entities**: `User`, `Account`, `Transaction` — JPA-managed, never exposed directly via API.
- **DTOs**: Separate request/response objects for every endpoint, so internal schema changes never leak into the API contract and sensitive fields (like password hashes) are never serialized.
- **Security layer**: `CustomUserDetailsService` bridges Spring Security to the JPA `User` entity; `JwtConfig` generates an RSA key pair and exposes `JwtEncoder`/`JwtDecoder` beans; `JwtAuthenticationConverter` is customized to read roles directly from the `scope` claim without the default `SCOPE_` prefix, so `@PreAuthorize("hasRole(...)")` checks work correctly against custom-issued tokens.

## Getting Started

### Prerequisites
- Java 17+
- Maven
- MySQL (running locally or remotely)

### Setup

1. Clone the repository
   ```bash
   git clone <repo-url>
   cd banking-management-system
   ```

2. Create the database
   ```sql
   CREATE DATABASE banking_app;
   ```

3. Configure `src/main/resources/application.properties`
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/banking_app
   spring.datasource.username=root
   spring.datasource.password=yourpassword
   spring.jpa.hibernate.ddl-auto=update
   ```

4. Run the application
   ```bash
   mvn spring-boot:run
   ```

5. Open Swagger UI
   ```
   http://localhost:8080/swagger-ui/index.html
   ```

> **Note:** The RSA key pair used for signing JWTs is generated fresh on every application restart. This means any previously issued tokens become invalid after a restart — log in again to get a new token. In a production deployment, this key pair would instead be loaded from a persisted file or secrets manager.

## API Endpoints

### Auth
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |

### Accounts
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/accounts` | Admin |
| GET | `/api/accounts/{id}` | Owner or Admin |
| GET | `/api/accounts/my-accounts` | Authenticated user |
| GET | `/api/accounts` | Admin |
| POST | `/api/accounts/{id}/deposit` | Admin |
| PATCH | `/api/accounts/{id}/status` | Admin |

### Transactions
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/transactions/transfer` | Account owner |
| POST | `/api/transactions/deposit/{accountId}` | Authenticated user |
| POST | `/api/transactions/withdraw/{accountId}` | Authenticated user |
| GET | `/api/transactions/history/{accountId}` | Authenticated user (paginated) |

## Testing the Transfer Flow

1. Register two users, then promote one to `ADMIN` (via direct DB update — there's no self-service admin promotion, by design).
2. Log in as the admin, create an account for each user, and deposit funds into one.
3. Log in as the funded account's owner, and call `/api/transactions/transfer` to move funds to the other account.
4. Verify both balances via `GET /api/accounts/{id}`.

The transfer endpoint enforces, in order: account existence, ownership of the source account, account active status, and sufficient balance — each with a distinct exception type and HTTP status code.

## Design Decisions Worth Noting

- **Account creation is admin-only.** Registering for login credentials and having a bank account opened are treated as separate actions — mirroring real-world KYC processes, and preventing a user from linking an account to an arbitrary `userId`.
- **No admin bypass on transfers.** While admins can *view* any account, they cannot transfer funds out of an account they don't own. Money movement is never impersonate-able, even by an admin role — a deliberate constraint, not an oversight.
- **BigDecimal for all monetary values.** `double` introduces floating-point rounding errors unacceptable in financial calculations; `BigDecimal` guarantees exact decimal arithmetic.
- **EnumType.STRING over EnumType.ORDINAL.** Enum values are persisted as their string names, not as ordinal integers — so adding new enum constants later can never silently corrupt existing data.

## Future Improvements

- Persist the RSA key pair instead of regenerating it on every restart
- Account-level audit log of all administrative actions
- Refresh token support
- Dockerized deployment with a docker-compose MySQL setup