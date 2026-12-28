# GenAI and backend evaluation

## Prompt → analysis → validation
1. **Prompt:** Generate REST test cases for a payroll API that derives salary from an employee record.
   **Result:** Reject invalid pay-month, negative amounts, employee access to another employee's payroll, duplicate employee/month, and non-admin deletion. Confirm gross = base + allowances and net = gross − deductions. Implemented in PayrollApiTest and PayrollCalculatorTest.
2. **Prompt:** Explain Mockito failing to initialize its inline mock maker in a restricted Java environment.
   **Result:** Byte Buddy needs an attachable agent. This environment has Java 21 with restricted attachment. The subclass mock maker is applicable when mocks are interfaces or non-final classes. The monolith test was re-run successfully with this configuration.
3. **Prompt:** Propose MySQL queries for department headcount and monthly payroll totals.
   **Result:** See ../MySQL/lab-queries.sql. H2 integration tests exercise JPQL and persistence; the SQL examples still need verification against a running MySQL instance.
4. **Prompt:** Review EmployeeService for reliable event delivery.
   **Result:** Publishing immediately after commit can lose events during failures. Added a transactional outbox and retrying publisher. The notification consumer uses employee ID for idempotency. Multi-instance concurrency, high availability and Kafka delivery still require real broker integration testing.
5. **Prompt:** Explain Spring Security's role validation.
   **Result:** A token's user-editable metadata cannot authorize admin operations. Derive only from trusted app_metadata, limit roles to known values and enforce ownership by JWT subject. Automated tests include spoofed user metadata.
6. **Prompt:** Generate API documentation from controllers.
   **Result:** See ../../Capstone_Project/documentation/API_CONTRACTS.md, the OpenAPI annotations and the Postman collection.

The GenAI exercise is documentation of the actual development work, not a claim that
live services or production data were used.
