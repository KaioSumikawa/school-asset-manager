# Runtime Validation Report

## Verdict

**NEEDS_SIGNOFF** — the application and test suite were validated with the available JDK 25 runtime and H2. A JDK 21 runtime and PostgreSQL instance were not available, so neither target-runtime execution nor production-database behavior is confirmed.

## Commands executed

| Command | Result |
| --- | --- |
| `.\mvnw.cmd clean verify` | **PASS** — Maven Wrapper 3.9.12; 22 tests, 0 failures, 0 errors, 0 skipped; build succeeded |
| `.\.github\modernize\integration-tests\run-layer1-tests.ps1` | **PASS** — all 13 Layer 1 integration tests passed |
| `.\mvnw.cmd spring-boot:run` | **Startup PASS** — default `dev` profile started on port 8080; the process was deliberately stopped after probing. Maven then reported exit code 1 because the running application process was terminated; this was not a startup failure. |

The machine's available JDK 25.0.5 was selected for execution. Maven compiled application and test code with Java release 21. JDK 21 is not installed, so execution on the actual Java 21 runtime remains pending.

## Startup and local HTTP checks

The `dev` application started successfully with Spring Boot 3.5.7, Tomcat on port 8080, Hibernate 6.6.33.Final, and H2 2.3.232. Hikari connected to `jdbc:h2:mem:schoolassetdb`; Hibernate created the `borrowers`, `devices`, and `loans` tables and their constraints. The H2 Console announced its `/h2-console` path.

On the running local application, these endpoints returned HTTP 200:

- `GET /api/devices`
- `GET /api/borrowers`
- `GET /api/dashboard`
- `GET /swagger-ui/index.html`
- `GET /v3/api-docs`
- `GET /h2-console`

The live API smoke flow also exercised device and borrower registration, loan and return, validation, duplicate operations, and missing-device handling. Observed outcomes included:

| Operation | HTTP status |
| --- | --- |
| Valid device/borrower/loan creation | 201 |
| Device and borrower listing; device read; dashboard | 200 |
| Invalid device request | 400 |
| Duplicate device, duplicate open loan, repeated return | 409 |
| Unknown device ID | 404 |
| Loan return | 200 |

The MockMvc integration tests additionally assert the borrower deactivation, loan/device status transitions, dashboard totals, and concurrent-loan outcome. These statuses are test results, not a claim that every response body was manually inspected through the live HTTP smoke flow.

## Profiles and security configuration

- **`dev`:** H2 in-memory database, schema update, SQL logging, and H2 Console enabled for local development. The H2 Console page returned HTTP 200 locally.
- **`test`:** isolated H2 database `schoolassetdb-test`, `create-drop`, H2 Console and SQL logging disabled. The full integration suite ran with this profile.
- **`prod`:** statically reviewed to use the PostgreSQL JDBC driver, `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, with Hibernate `validate`. No production credentials are stored in the repository. No PostgreSQL connection or production startup was attempted.
- `spring.jpa.open-in-view=false` is configured commonly. The dev startup completed with the final configuration.
- The API does not implement authentication or authorization. Do not expose it directly to untrusted networks.
- CORS origins are profile-configured: dev/test allow `http://localhost:5173`, while production requires `CORS_ALLOWED_ORIGINS` as a comma-separated list of exact origins. The application rejects `*` and does not enable credentials. MockMvc tests verify allowed and untrusted origins, preflight methods and headers, and credential absence under `test`. Production CORS was not exercised; no production origin or PostgreSQL deployment was available.
- A live dev-profile `OPTIONS /api/devices` preflight returned 200 for `http://localhost:5173` and returned 403 for `https://untrusted.example`. The response allowed `GET,POST,PUT,PATCH,DELETE,OPTIONS` and the requested `Content-Type, X-Requested-With` headers; it did not include `Access-Control-Allow-Credentials`.

## Environment notes and unverified work

- Docker was unavailable (Docker Desktop engine pipe was missing); no Docker/Testcontainers or PostgreSQL integration run was possible. H2 was used as the available local test database.
- The dev database is in memory; its data does not persist after the process stops.
- JDK 21 runtime verification remains pending even though Java 21 release compilation succeeded.
- Validate PostgreSQL schema, dialect, locking, and transactions against a real PostgreSQL service before production use.
- JDK 25 emitted non-fatal warnings for Jansi native access, Lombok's `sun.misc.Unsafe` usage, and Mockito's dynamic Java-agent attachment.
