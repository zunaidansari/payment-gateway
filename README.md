# Payment Gateway

A payment-processing REST service built with Spring Boot. It models the lifecycle of a payment (create, capture, refund) and protects against duplicate requests with idempotency keys.

## Features

- Create payments with an optional idempotency key, so a retried request returns the original transaction instead of charging twice
- Capture an authorised payment and refund a captured one
- Transaction states: `PENDING`, `AUTHORIZED`, `CAPTURED`, `REFUNDED`, `FAILED`
- Amounts stored in the smallest currency unit (for example paise) to avoid floating-point errors
- Request validation and transactional service methods

## API

Base path: `/api/v1/payments`

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/v1/payments` | Create a payment (supports an idempotency key) |
| `PUT` | `/api/v1/payments/{transactionId}/capture` | Capture an authorised payment |
| `POST` | `/api/v1/payments/{transactionId}/refund` | Refund a payment |

## Tech stack

Java, Spring Boot, Spring Web, Spring Data JPA (Hibernate), Bean Validation, MySQL, Maven.

## Project structure

```
controller/   REST endpoints
service/      Payment business logic and idempotency handling
domain/       Transaction and IdempotencyKey entities
repository/   Spring Data JPA repositories
dto/          Request and response models
```

## Running locally

1. Create a MySQL database named `paymentdb`.
2. Set your own database URL, username and password in `src/main/resources/application.properties`. Use your own local credentials, and keep real secrets out of version control (environment variables are the safer choice).
3. Start the service:

```bash
./mvnw spring-boot:run
```

The service listens on port 8080.
