# Employee Management and Payroll System

**WTN Phase 2 — Roll number 2300032775**

Repository: [WTN_Phase2_2300032775](https://github.com/klu2300032775/WTN_Phase2_2300032775).
The repository root contains the two required submission folders, Capstone_Project and Lab_Practice_Exercises, plus the submission overview README. [Lab exercises](../Lab_Practice_Exercises/README.md) contain the completed coursework sources.

Wipro TalentNext Java Spring Boot lab and capstone. **MySQL is the only application database.**
The project contains React and Angular clients, three business microservices, an authentication service,
Eureka discovery, API Gateway, Kafka and a separate Java monolith for academic labs.
Authentication uses BCrypt-hashed MySQL accounts and RSA JWTs with ADMIN, HR and EMPLOYEE roles.
Both frontends use the same Spring Boot API; no third-party authentication service is required.

## Quick local setup
Clone the repository (authenticate with GitHub if prompted), then enter the capstone directory:

```bash
git clone https://github.com/klu2300032775/WTN_Phase2_2300032775.git
cd WTN_Phase2_2300032775/Capstone_Project
```

No ZIP extraction is required after the source has been committed. Run the following commands in this directory.

1. Install a complete JDK 17, Maven 3.9+, Node.js 22, Docker with Compose, and OpenSSL.
2. Copy `.env.example` to `.env`. Replace the MySQL passwords and bootstrap administrator password
   with unique secrets; keep this file private. Set variables in your shell (for a simple shell-compatible
   local .env file, use `set -a; source .env; set +a`).
3. Run `scripts/start-local.sh`. It creates local RSA keys if necessary, starts MySQL/Kafka, builds the
   Java modules and starts Eureka, auth, employee, department, payroll and gateway services.
4. React: `cd Frontend/react-app && npm ci && npm run dev`. Open http://localhost:5173.
5. Angular alternative: `cd Frontend/angular-app && npm ci && npm start`. Open http://localhost:4200.
6. Use the first administrator from your private .env. Create HR and employee accounts in User accounts.
   Link the employee account UUID to a fictional employee record.
7. From a fresh terminal in Capstone_Project, load the private .env as in step 2. Launch the monolith lab separately with `cd Backend && mvn -pl employee-monolith spring-boot:run`
   on port 8090. Swagger UI is available on individual REST services.
8. Run `mvn -f Backend/pom.xml test`, `node --test ../Lab_Practice_Exercises/NodeJS/payroll-report.test.mjs` and the frontend
   production builds. Import the Postman collection. Read documentation/TEST_REPORT.md for actual
   verification status.

## Deployment

For a single-VM container deployment with HTTPS, see [deployment guide](documentation/DEPLOYMENT.md) and `compose.deploy.yml`.

## Development documentation
- `documentation/AUTH_SETUP.md` — local MySQL and RSA JWT setup.
- `documentation/ARCHITECTURE.md` — architecture and database design.
- `documentation/API_CONTRACTS.md` — API contract and role matrix.
- `documentation/LAB_SUBMISSION.md` — day-wise course adaptation and demonstration guide.
- `documentation/GENAI_LAB.md` — GenAI exercises.
- `documentation/TEST_REPORT.md` — actual test evidence and limits.
- `documentation/postman/` and `Database/` — API collection and SQL examples.
- `scripts/smoke-live.sh` — read-only live checks using a test user JWT.

The React and Angular /lab pages provide fictional learning examples. The development-only payroll
calculation is not statutory or financial software. Use fictional data. Runtime testing requires a
working local Docker/MySQL/Kafka setup. The optional read-only GitHub Actions workflow template is retained under [documentation/ci](documentation/ci/README.md) to keep the submission root limited to the two required folders. It is not active unless copied back to the standard workflow location.

See the [lab submission README](../Lab_Practice_Exercises/README.md) for the lab structure.
