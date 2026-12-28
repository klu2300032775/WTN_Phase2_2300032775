# WTN Phase 2 — 2300032775

**Capstone:** Employee Management and Payroll System

The complete updated source is in [WTN_Phase2_2300032775.zip](WTN_Phase2_2300032775.zip) (286 files). This supersedes the earlier checkpoint ZIPs. The archive is committed on main; the individual source files still need to be extracted and committed before university submission.

## Submission structure (inside the final archive)

```text
WTN_Phase2_2300032775/
├── Lab_Practice_Exercises/
│   ├── Spring_Boot/
│   ├── Microservices/
│   ├── MySQL/
│   ├── React/
│   ├── Angular/
│   ├── NodeJS/
│   ├── TypeScript/
│   ├── GenAI/
│   └── README.md
└── Capstone_Project/
    ├── Frontend/
    │   ├── react-app/
    │   └── angular-app/
    ├── Backend/
    ├── Database/
    ├── documentation/
    ├── infrastructure/
    ├── scripts/
    ├── tests/
    ├── docker-compose.yml
    └── README.md
```

## 1. Clone, verify and extract the final source

Install Git and unzip. Use Bash (WSL on Windows) and authenticate with the KL GitHub account. Run these commands in a fresh clone only, not over existing local changes:

```bash
git clone https://github.com/klu2300032775/WTN_Phase2_2300032775.git
cd WTN_Phase2_2300032775
printf '%s  %s\n' '593b293beb462986d0f9cf4e7183944b0c4bbd1e027f9ed32afffe949567bf96' 'WTN_Phase2_2300032775.zip' | sha256sum -c -
# On macOS, substitute shasum -a 256 -c - for sha256sum -c -.
tmp=$(mktemp -d)
unzip -q WTN_Phase2_2300032775.zip -d "$tmp"
cp -a "$tmp/WTN_Phase2_2300032775/." .
```

For final submission, commit the extracted source directly to GitHub:

```bash
git add -- .github .gitignore README.md Capstone_Project Lab_Practice_Exercises
git status --short
git commit -m "Submit WTN Phase 2 capstone and lab source files"
git push origin main
```

Do not submit the URL until both required folders and their source files are visible on GitHub. The earlier ZIPs are historical backups and the old unpack-source.sh extracts the earlier checkpoint, not this final archive.

## 2. Run locally

Install a full JDK 17, Maven 3.9+, Node.js 22, Docker with Compose, and OpenSSL. Start Docker first. In the repository root:

```bash
cd Capstone_Project
cp .env.example .env
# Edit .env and replace every password placeholder with a unique secret.
set -a; source .env; set +a
bash scripts/start-local.sh
```

Leave that terminal running. This starts MySQL, Kafka, Eureka, authentication, employee, department, payroll and gateway services. MySQL schemas are initialized from Database/init.sql and Hibernate creates application tables. Never commit .env or private keys.

In a second terminal from the repository root:

```bash
cd Capstone_Project/Frontend/react-app
npm ci
npm run dev
```

Open http://localhost:5173. For Angular, from the repository root:

```bash
cd Capstone_Project/Frontend/angular-app
npm ci
npm start
```

Open http://localhost:4200. Gateway: http://localhost:8080. Eureka: http://localhost:8761. Log in using the administrator configured in the private .env.

## 3. Tests and evidence

From the extracted repository root:

```bash
mvn -f Capstone_Project/Backend/pom.xml test
node --test Lab_Practice_Exercises/NodeJS/payroll-report.test.mjs
npm --prefix Capstone_Project/Frontend/react-app test
npm --prefix Capstone_Project/Frontend/react-app run build
npm --prefix Capstone_Project/Frontend/angular-app run build
```

Previous live verification: 31 HTTP checks, 15 browser checks and 16 Java tests, with actual screenshots under Capstone_Project/documentation/evidence. Fresh layout validation and Node/TypeScript checks passed after reorganization; full integration runs were not repeated. See Capstone_Project/documentation/TEST_REPORT.md and SUBMISSION_LAYOUT_CHECK.md for actual evidence and limitations.

Use fictional employee data only. Cloud deployment is optional and not yet verified. Deadline: 30 December 2026.
