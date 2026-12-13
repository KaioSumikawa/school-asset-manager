# School Asset Manager

School Asset Manager is a REST API for tracking school equipment, its assigned borrowers, and the lending and return process.

## Problem statement

Schools need a consistent way to identify devices, record who is responsible for them, and see which items are available, in use, under maintenance, or overdue for return. This API centralizes those inventory and loan records and enforces the implemented business rules.

## Implemented capabilities

- Register, search, update, and delete devices. A device with loan history cannot be deleted.
- Track device statuses: available, in use, under maintenance, and retired.
- Register, search, update, and deactivate borrowers while retaining their loan history.
- Record device loans and returns, including optional expected return dates and notes.
- List all, open, returned, and overdue loans; query loan history by device or borrower.
- Prevent loans for unavailable devices and inactive borrowers, and prevent repeated returns.
- Retrieve dashboard counts for device types and statuses, open and overdue loans, and active borrowers.
- Validate request bodies and return centralized API error responses.
- Publish OpenAPI documentation and the Swagger UI.

## Technology stack

- Java 25 (LTS)
- Spring Boot 3.5.7
- Spring Web, Spring Data JPA, and Spring Validation
- H2 for local development and tests
- PostgreSQL JDBC driver for the production profile
- Springdoc OpenAPI
- JUnit 5, Mockito, Spring Boot Test, and MockMvc
- Maven Wrapper 3.9.12

## Architecture

The application uses a layered structure under `com.school.assetmanager`:

- `controller` exposes the REST endpoints.
- `service` and `service.impl` contain application operations and business rules.
- `repository` contains Spring Data JPA persistence interfaces.
- `model` contains JPA entities.
- `dto.request` and `dto.response` define API payloads.
- `enums` defines device types and statuses.
- `exception` contains business exceptions and centralized error handling.
- `config` contains web and OpenAPI configuration.

## Prerequisites

- JDK 25
- A network connection on the first Maven Wrapper run so it can download Maven and dependencies

A global Maven installation is not required.

## Run locally

The default profile is `dev`, which uses an in-memory H2 database:

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`.

## Tests

Run the test suite with:

```powershell
.\mvnw.cmd clean verify
```

The suite contains 22 tests: 9 Mockito-based unit tests across two classes and 13 Layer 1 integration tests across six classes. The integration tests use the Spring application context, MockMvc, and the isolated H2 `test` profile to cover device and borrower APIs, loan/return rules, CORS behavior, concurrent loans, and dashboard totals.

To run only the Layer 1 integration tests on Windows, use `.github/modernize/integration-tests/run-layer1-tests.ps1`. The runner reports when Docker is unavailable and uses the configured H2 fallback.

## Database profiles

### `dev` (default)

- H2 in-memory database: `jdbc:h2:mem:schoolassetdb`
- User: `sa`; password: blank
- Hibernate schema mode: `update`
- SQL statement logging and the H2 Console are enabled for local development

Open the H2 Console at `http://localhost:8080/h2-console`. Use the JDBC URL above, user `sa`, and a blank password.

### `test`

Uses a separate in-memory database, `jdbc:h2:mem:schoolassetdb-test`, with `create-drop` schema handling. The H2 Console and SQL logging are disabled. Integration tests activate this profile automatically; the Mockito-only unit tests do not start Spring.

Activate a profile in PowerShell by setting `SPRING_PROFILES_ACTIVE` before starting the application or running tests:

```powershell
$env:SPRING_PROFILES_ACTIVE = "test"
.\mvnw.cmd spring-boot:run
```

### `prod`

Uses PostgreSQL. Set `SPRING_PROFILES_ACTIVE=prod` and provide these environment variables through the deployment environment:

- `DB_URL` — for example, a PostgreSQL JDBC URL such as `jdbc:postgresql://db-host:5432/school_asset_manager`
- `DB_USERNAME`
- `DB_PASSWORD` — inject this from a secret store; do not commit it

The profile validates the existing schema (`ddl-auto=validate`), does not enable the H2 Console, and does not log SQL. A PostgreSQL database and a schema matching the JPA entities must be provisioned before startup. No database migration tool is currently configured.

The PostgreSQL profile is opt-in; local development continues to use H2.
The API currently has no authentication or authorization. Do not expose it directly to untrusted networks; production deployments need appropriate network controls until access control is implemented.

CORS allows `http://localhost:5173` in `dev` and `test`. In `prod`, set `CORS_ALLOWED_ORIGINS` to a comma-separated list of exact authorized origins (for example, `https://assets.example.edu`). The application rejects a wildcard origin. CORS credentials are not enabled.

## OpenAPI documentation

When the application is running, visit:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## REST endpoints

All endpoints are under `/api`.

### Devices

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/devices` | List/filter devices using optional `type`, `status`, `assetTag`, and `model` query parameters |
| `GET` | `/api/devices/{id}` | Get a device |
| `POST` | `/api/devices` | Register a device |
| `PUT` | `/api/devices/{id}` | Update a device |
| `DELETE` | `/api/devices/{id}` | Delete a device only when it has no loan history |

### Borrowers

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/borrowers` | List/filter borrowers using optional `active` and `name` query parameters |
| `GET` | `/api/borrowers/{id}` | Get a borrower |
| `POST` | `/api/borrowers` | Register a borrower |
| `PUT` | `/api/borrowers/{id}` | Update a borrower |
| `PATCH` | `/api/borrowers/{id}/deactivate` | Deactivate a borrower without removing loan history |

### Loans

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/loans` | List all loans |
| `GET` | `/api/loans/open` | List open loans |
| `GET` | `/api/loans/returned` | List returned loans |
| `GET` | `/api/loans/overdue` | List overdue loans |
| `GET` | `/api/loans/{id}` | Get a loan |
| `POST` | `/api/loans` | Record a device loan |
| `PATCH` | `/api/loans/{id}/return` | Record a return |
| `GET` | `/api/loans/device/{deviceId}/history` | Get a device's loan history |
| `GET` | `/api/loans/borrower/{borrowerId}` | List loans for a borrower |

### Dashboard

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/dashboard` | Get inventory, loan, overdue, and active-borrower counts |

## Project structure

```text
.
├── .mvn/wrapper/                 # Maven Wrapper configuration
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/school/assetmanager
    │   │   ├── config
    │   │   ├── controller
    │   │   ├── dto/request
    │   │   ├── dto/response
    │   │   ├── enums
    │   │   ├── exception
    │   │   ├── model
    │   │   ├── repository
    │   │   └── service
    │   └── resources
    │       ├── application.properties
    │       ├── application-dev.properties
    │       ├── application-test.properties
    │       └── application-prod.properties
    └── test/java/com/school/assetmanager
        ├── integration
        └── service/impl
```

## Potential next steps

These are suggestions, not implemented features:

- Add database migrations and run integration tests against a real PostgreSQL instance.
- Add authentication and authorization if the API is exposed beyond a trusted local environment.
- Configure and validate the production frontend origin for CORS.
- Add CI checks for Java 25, tests, and dependency updates.
- Provision and validate the production PostgreSQL schema and deployment configuration.
