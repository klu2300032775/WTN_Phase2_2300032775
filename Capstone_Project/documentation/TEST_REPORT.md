# Checkpoint 04 — Runtime and browser verification
## Previously verified compilation and automated tests (checkpoint 03)
- Java: 16 JUnit test methods passed across the monolith, auth, employee, department, payroll, and gateway modules. The Eureka module compiled (no test class). Initial gateway CORS test failed; corrected gateway and separately re-ran successfully.
- Auth: actual BCrypt hash, real RSA signed JWT, valid issuer/audience/expiry validation, login failure, tampered token rejection, administrator-only account creation, public-only JWKS. Test accounts persisted in disposable H2.
- Employee/department/payroll: REST/MockMvc CRUD, role/ownership restrictions, validation, payroll identity/base-salary lookup, duplicate detection, outbox persistence, consumer idempotency and circuit breaker fallback. Business service tests mock JWT decoders and external service clients where necessary.
- Gateway: real local HTTP server and JWKS, signed token accepted, wrong audience rejected, unauthenticated request denied, CORS allow/deny, routing and authorization forwarding. Downstream endpoints are test doubles, not a running Eureka cluster.
- React: TypeScript/Vite production build plus three Vitest API client tests passed.
- Angular: TypeScript/Angular production build passed.
- Node: one HTTP/stream/CSV/JSON test passed. TypeScript sample compiled and displayed expected total 70000.
- Java runtime in the execution environment is 21 with source/target 17 because the installed runtime lacks ct.sym. A normal full JDK 17 is required for the submission configuration `mvn test`.


## Live runtime verification (28 December 2026)
- MySQL Community 8.4.13 and Kafka 3.9.1 ran as real standalone processes because Docker was unavailable. Seven Spring Boot application modules, Eureka discovery, JWT auth, gateway, both built frontends and the academic monolith were exercised.
- Previous local run passed 31 HTTP API checks. MySQL rows independently confirmed gross 35,000 and net 33,000; Kafka onboarding event delivery persisted to MySQL. See `evidence/live-api-results.txt`, `evidence/mysql-proof.txt` and `evidence/kafka-topic-proof.txt`.
- Browser run: real Chrome for Testing 131.0.6778.85 with Playwright 1.62.1. Actual React and Angular clients accessed the running Java API using real MySQL accounts and fictional records. Final result: 15 passing checkpoints and no uncaught browser errors. The test created an account, department, employee and payroll, edited/searched employee, checked employee restrictions, read the same data in Angular and signed out.
- Two earlier browser test attempts stopped on incorrect test assumptions (role-dropdown locator and route after re-login). Both test assumptions were corrected; the final run completed. The SQL proof retains fictional records created during the earlier attempt; onboarding event for employee ID 1 is shown, whereas the final browser run used ID 2. The earlier 31-check verification is the authoritative Kafka delivery test.
- Screenshots in `evidence/browser/` were captured directly from locally running applications at desktop viewport 1440 x 960. Angular toolbar controls have limited contrast and the UI has not been audited for mobile layout/accessibility. No complete exhaustive audit is claimed.

## Remaining
- Deployment configuration created and parsed as YAML; Docker image builds, Caddy HTTPS certificates, and external cloud VM hosting have not been tested. No public app URL yet. Runtime local processes were stopped after verification.
- The browser suite does not test every operation or role combination; the prior Java/API tests cover additional negative cases.
- This is educational payroll arithmetic, not production financial software.
