# Integration Test Summary

## Tests added

All six classes use the JUnit `Layer1` tag and run through the application context with MockMvc and the isolated H2 `test` profile.

| Test class | Methods | Coverage |
| --- | ---: | --- |
| `src/test/java/com/school/assetmanager/integration/DeviceApiL1Test.java` | 2 | Device creation, read/list, default status, duplicate asset tag, request validation |
| `src/test/java/com/school/assetmanager/integration/BorrowerApiL1Test.java` | 2 | Borrower creation, read/list, deactivation, required-field validation |
| `src/test/java/com/school/assetmanager/integration/LoanLifecycleL1Test.java` | 2 | Loan and return lifecycle, device status changes, duplicate loan/return, inactive borrower, past date, missing device |
| `src/test/java/com/school/assetmanager/integration/DashboardApiL1Test.java` | 1 | Dashboard counts derived from persisted devices, borrower, and open loan |
| `src/test/java/com/school/assetmanager/integration/ConcurrentLoanL1Test.java` | 1 | Concurrent requests: exactly one loan succeeds and one conflicts |
| `src/test/java/com/school/assetmanager/integration/CorsApiL1Test.java` | 5 | Multiple allowed origins, preflight methods/headers, untrusted-origin rejection, wildcard guard |

The existing unit suite has 9 tests in `DeviceServiceImplTest` and `LoanServiceImplTest`. The total suite is 22 tests.

## Coverage improvement and code changes

The integration coverage now exercises the HTTP/controller, service, repository, and H2 persistence path for the listed scenarios, including one concurrent loan race and CORS processing. No entities, DTOs, services, repositories, or controllers were changed. CORS is externalized by profile; credentials remain disabled and wildcard origins are rejected.

## Results

- `.\mvnw.cmd clean verify` — **PASS**, 22 tests; 0 failures, 0 errors, 0 skipped.
- `.\.github\modernize\integration-tests\run-layer1-tests.ps1` — **PASS**, 13 Layer 1 tests.
- Build/test runtime: JDK 25.0.5 with Java 21 release compilation. JDK 21 itself was not available.
- Docker was unavailable, so no Testcontainers/PostgreSQL test was run. The integration suite uses the project's H2 test profile.
- CORS behavior was tested with MockMvc under `test`; production-origin behavior was not executed in a production environment.
- A live `dev` preflight to `OPTIONS /api/devices` returned 200 for `http://localhost:5173`, with the configured methods and requested headers and no credentials header; an untrusted origin returned 403.

## Rerun

From the repository root:

```powershell
.\mvnw.cmd clean verify
.\.github\modernize\integration-tests\run-layer1-tests.ps1
```

The runner has a matching `run-layer1-tests.sh` variant for Unix-like shells.

## Remaining gaps

- Run the suite on an actual JDK 21 runtime.
- Validate the `prod` profile against PostgreSQL, including schema validation and concurrent locking.
- Add database migrations and validate the production schema lifecycle.
- Docker-backed tests were not possible in the current environment.
