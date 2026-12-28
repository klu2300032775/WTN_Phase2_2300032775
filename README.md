# Employee Management and Payroll System

Wipro TalentNext Java Spring Boot lab and capstone. **MySQL is the only application database.** React and Angular clients, Eureka, API Gateway, JWT auth, employee, department and payroll microservices, Kafka, and a separate academic monolith. Use fictional employee data only.

## 1. Clone and extract the verified source

The full source (including all configuration files, tests, database initialization and proof screenshots) is in Checkpoint 04. The repository's local bootstrap verifies its SHA-256 before extracting it; it does not overwrite local files or push anything remotely.

```bash
git clone https://github.com/klu2300032775/Employee-Management-and-Payroll-System.git
cd Employee-Management-and-Payroll-System
bash unpack-source.sh
```

If already cloned: run `git pull origin main` then `bash unpack-source.sh`. Skip unpacking if the source folders are already present. The repository is private; authenticate with your university GitHub account.

## 2. Prerequisites

JDK 17, Maven 3.9+, Node.js 22, Docker Desktop/Compose, Git, Bash, unzip, OpenSSL. On Windows use WSL2 with Docker integration. Start Docker Desktop first.

## 3. Environment and database setup

```bash
cp .env.example .env
# Edit .env and replace example passwords with unique private secrets.
set -a; source .env; set +a
bash scripts/start-local.sh
```

Keep this terminal open. This script creates RSA JWT keys, starts MySQL 8.4 and Kafka through Docker Compose, packages the backend, and launches the services. MySQL's initialization script is `infrastructure/mysql/init.sql`; on a fresh volume it creates and grants access to the five schemas: authdb, employeedb, departmentdb, payrolldb, and monolithdb. Hibernate creates the tables when the services start. No manual SQL import is necessary on a fresh install. The configured admin account is bootstrapped from .env; no password or private key should be committed.

To inspect the database from another terminal:

```bash
docker compose ps
docker compose exec mysql mysql -u wtn -p
```

Enter your MYSQL_PASSWORD at the prompt, then run `SHOW DATABASES;` and `USE employeedb; SHOW TABLES;`.

## 4. Frontends and academic monolith

Terminal 2, from the project root:
```bash
cd frontend/react-app && npm ci && npm run dev
```

Terminal 3, from the project root:
```bash
cd frontend/angular-app && npm ci && npm start
```

Terminal 4, from the project root:
```bash
set -a; source .env; set +a
cd backend && mvn -pl employee-monolith spring-boot:run
```

| Service | Port | URL |
|---|---:|---|
| React | 5173 | http://localhost:5173 |
| Angular | 4200 | http://localhost:4200 |
| API Gateway | 8080 | http://localhost:8080/actuator/health |
| Employee | 8081 | http://localhost:8081/swagger-ui/index.html |
| Department | 8082 | http://localhost:8082/swagger-ui/index.html |
| Payroll | 8083 | http://localhost:8083/swagger-ui/index.html |
| Auth | 8084 | http://localhost:8084/auth/jwks |
| Eureka | 8761 | http://localhost:8761 |
| Monolith | 8090 | http://localhost:8090/swagger-ui/index.html |
| MySQL | 3306 | MySQL client |
| Kafka | 9092 | Kafka client |

Allow service discovery time to register; retry the login after all services are ready. Sign in with the administrator configured in .env, create an employee account, link the UUID to a fictional employee record, and generate payroll (base 30000, allowances 5000, deductions 2000; net 33000).

## 5. Test and stop

From the project root run `mvn -f backend/pom.xml test`, `node --test labs/node/payroll-report.test.mjs`, and `npm --prefix frontend/react-app test`. For browser tests run `npm install --prefix tests/browser`, install Chromium with Playwright in tests/browser, load .env and run `node tests/browser/live-e2e.cjs`. Use a fictional demo database. Prior verification: 16 Java tests, 31 live HTTP checks, 15 browser checks across React and Angular; screenshots and logs in documentation/evidence.

Stop the running application terminals with Ctrl+C. Run `docker compose down` to stop MySQL/Kafka without deleting database volumes. Do not use down -v unless intentionally resetting data.

## 6. Reference documentation (available after extraction)

- documentation/AUTH_SETUP.md — local MySQL and JWT setup.
- documentation/ARCHITECTURE.md — architecture and database design.
- documentation/API_CONTRACTS.md — REST contracts and roles.
- documentation/LAB_SUBMISSION.md and GENAI_LAB.md — academic labs.
- documentation/TEST_REPORT.md — evidence and limitations.
- documentation/postman/ and documentation/sql/ — API collection and SQL examples.
- documentation/DEPLOYMENT.md and compose.deploy.yml — proposed single-VM deployment; Docker deployment is not yet live-tested.

The complete core stack passed local functional tests using real MySQL/Kafka. This is an academic payroll application, not statutory or production financial software. No cloud deployment is required for a local demo.
