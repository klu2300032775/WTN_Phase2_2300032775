# Employee Management and Payroll System

Wipro TalentNext Java Spring Boot lab and capstone. **MySQL is the only application database.**
The project contains React and Angular clients, three business microservices, an authentication service,
Eureka discovery, API Gateway, Kafka and a separate Java monolith for academic labs.
Authentication uses BCrypt-hashed MySQL accounts and RSA JWTs with ADMIN, HR and EMPLOYEE roles.
Both frontends use the same Spring Boot API; no third-party authentication service is required.

## Quick local setup

1. Install a complete JDK 17, Maven 3.9+, Node.js 22, Docker with Compose, and OpenSSL.
2. Copy `.env.example` to `.env`. Replace the MySQL passwords and bootstrap administrator password
   with unique secrets; keep this file private. Set variables in your shell (for a simple shell-compatible
   local .env file, use `set -a; source .env; set +a`).
3. Run `scripts/start-local.sh`. It creates local RSA keys if necessary, starts MySQL/Kafka, builds the
   Java modules and starts Eureka, auth, employee, department, payroll and gateway services.
4. React: `cd frontend/react-app && npm ci && npm run dev`. Open http://localhost:5173.
5. Angular alternative: `cd frontend/angular-app && npm ci && npm start`. Open http://localhost:4200.
6. Use the first administrator from your private .env. Create HR and employee accounts in User accounts.
   Link the employee account UUID to a fictional employee record.
7. Launch the monolith lab separately with `cd backend && mvn -pl employee-monolith spring-boot:run`
   on port 8090. Swagger UI is available on individual REST services.
8. Run `mvn -f backend/pom.xml test`, `node --test labs/node/payroll-report.test.mjs` and the frontend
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
- `documentation/postman/` and `documentation/sql/` — API collection and SQL examples.
- `scripts/smoke-live.sh` — read-only live checks using a test user JWT.

The React and Angular /lab pages provide fictional learning examples. The development-only payroll
calculation is not statutory or financial software. Use fictional data. Runtime testing requires a
working local Docker/MySQL/Kafka setup. The GitHub Actions workflow runs only when the extracted
source tree is committed, not when the ZIP alone is uploaded.

Repository: https://github.com/klu2300032775/Employee-Management-and-Payroll-System
