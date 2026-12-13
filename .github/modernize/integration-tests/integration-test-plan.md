# Integration Test Plan

## Application and baseline

- Application type: JSON REST API; the product has no browser-rendered application UI.
- Stack: Java 21, Spring Boot 3.5.7, Spring MVC, Spring Data JPA, Hibernate, H2 test profile.
- Current test assets: 22 methods total. The baseline had two Mockito unit-test classes and nine methods; this work adds 13 integration methods in six Layer 1 classes. There is no browser E2E suite.
- User-specified target: controller-to-service-to-repository persistence tests using MockMvc and isolated H2.

## Environment and test tiers

- Docker: unavailable. `docker info` failed because the Docker Desktop named pipe `//./pipe/dockerDesktopLinuxEngine` does not exist. Tests use the explicitly configured H2 test profile as an infrastructure fallback; this does not validate PostgreSQL behavior.
- Node.js: available (`v22.16.0`, npm/npx `10.9.2`).
- Browser tier: not applicable to the product API; Swagger UI is API documentation, not the application frontend. Use MockMvc for API journeys; no Playwright installation was attempted.
- External services: none. Tests use the real application context and H2, with no mocked repositories or services.

## Test isolation

- Activate `test` using `@ActiveProfiles("test")`.
- Use `jdbc:h2:mem:schoolassetdb-test` and `create-drop`.
- Use test-managed transactions for ordinary API tests so database changes roll back. The concurrent loan test runs independent HTTP transactions and removes its committed records in cleanup.
- Generate unique asset tags and borrower names; do not rely on pre-existing records.
- No shared test base class is needed; each test class uses the same Spring Boot test configuration.

## Critical journeys and acceptance criteria

1. Device lifecycle: create a device, read it back by ID and through filtered listing; confirm default `AVAILABLE` status; reject duplicate asset tags and invalid required fields.
2. Borrower lifecycle: create and retrieve a borrower, deactivate it, and query it by active status; reject missing required data.
3. Loan lifecycle: create device and borrower through API requests, create a loan, observe `IN_USE`, reject a second open loan, return the loan, observe `AVAILABLE`, and reject a repeated return.
4. Business-rule failures: reject loans for inactive borrowers, past return dates, and missing resources with the expected HTTP status.
5. Dashboard: create two device types, one borrower, and an open loan; assert persisted totals and status counts.
6. Concurrent loan requests: submit two simultaneous requests for one available device; assert exactly one succeeds with HTTP 201 and the other conflicts with HTTP 409.
7. CORS: allow the configured local origin, reject an untrusted preflight, and verify allowed methods, requested headers, and disabled credentials.

Each journey passes only when MockMvc receives the expected status and JSON values from the full Spring context backed by H2.

## Scope and known gaps

- API authentication does not exist and must not be added under the current request. Authentication failure cases are therefore out of scope; validation and business-rule failures are tested instead.
- H2 does not prove PostgreSQL-specific behavior. No PostgreSQL-only SQL or migration scripts were found in the application resources or repository declarations. PostgreSQL locking, dialect inference, and schema validation still require a real PostgreSQL validation.
- The concurrent test exercises the application path with H2, but does not establish PostgreSQL locking behavior or represent a broader load test.
- No browser rendering test is applicable to this API-only backend.
- `spring.jpa.open-in-view=false` is set in common configuration; the full Spring test context starts without relying on Open EntityManager in View.
- CORS integration tests run with the `test` profile, which allows the local frontend origin and a second test origin. The `prod` origin placeholder and wildcard guard are reviewed/configured, but production-origin behavior was not run against a deployed environment.

## Execution results

- `.\mvnw.cmd clean verify`: 22 tests, 0 failures, 0 errors, 0 skipped; build succeeded.
- `.\.github\modernize\integration-tests\run-layer1-tests.ps1`: 13 Layer 1 tests passed.
- Both commands ran with JDK 25.0.5 while Maven compiled source and tests with `--release 21`. JDK 21 is not installed in the environment.
- Docker-backed tests were not run because Docker is unavailable; H2 is the documented fallback.
- PostgreSQL profile behavior remains statically reviewed only; no PostgreSQL connection was available.
