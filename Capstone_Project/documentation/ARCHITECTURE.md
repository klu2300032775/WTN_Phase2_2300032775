# System architecture

```mermaid
flowchart LR
    U[Admin / HR / Employee] --> UI[React or Angular]
    UI -->|Sign in through gateway| G
    G --> AUTH[Spring Security Auth :8084]
    AUTH -->|Signed access token| UI
    AUTH --> AD[(MySQL authdb)]
    UI -->|Bearer token| G[Gateway :8080]
    G --> E[Employee :8081]
    G --> D[Department :8082]
    G --> P[Payroll :8083]
    G -. discovery .-> R
    AUTH -. register .-> R[Eureka :8761]
    E -. register .-> R
    D -. register .-> R
    P -. register .-> R
    E -->|OpenFeign plus circuit breaker| D
    P -->|OpenFeign verifies owner and salary| E
    E --> ED[(Employee DB / outbox)]
    D --> DD[(Department DB)]
    P --> PD[(Payroll DB / notification)]
    ED -->|Retry publisher| K[Kafka employee-events]
    K -->|Consume onboarding| P
```

## Monolithic lab design

```mermaid
flowchart LR
   HTTP[REST controllers :8090] --> S[Employee service]
   HTTP --> C[Department / training catalog]
   HTTP --> PR[Payroll preview]
   S --> JPA[JPA repositories]
   C --> JPA
   PR --> S
   JPA --> DB[(monolithdb)]
```

A monolith shares one deployment and schema. Microservices isolate the schemas and
deployments; discovery and network calls introduce partial failure and eventual consistency.
The payroll service derives salary and ownership from the employee service; it does not trust
client-supplied payroll ownership or base salary.

## Entity relationships

```mermaid
erDiagram
 EMPLOYEE ||--o| ADDRESS : monolith
 DEPARTMENT ||--o{ EMPLOYEE : monolith
 EMPLOYEE }o--o{ TRAINING_PROGRAM : monolith
 EMPLOYEE ||--o{ PAYROLL_RECORD : logical-cross-service
 EMPLOYEE ||--o{ EMPLOYEE_OUTBOX : produces
 EMPLOYEE ||--o| ONBOARDING_NOTIFICATION : logical-cross-service
 EMPLOYEE {
  bigint id PK
  string employee_number UK
  string email UK
  string owner_subject UK
  decimal monthly_base_salary
 }
 PAYROLL_RECORD {
  bigint id PK
  bigint employee_id
  string pay_month
  decimal gross_salary
  decimal net_salary
  string owner_subject
 }
 EMPLOYEE_OUTBOX {
  bigint id PK
  bigint employee_id
  string payload
  datetime created_at
 }
```

Microservice relationships are logical references across independent schemas, not database
foreign keys. Payroll has a unique employee/month constraint. Outbox rows are created in
the employee transaction and retried after failure; delivery is at least once. The consumer
stores one notification per employee. This single-publisher educational design needs locking
and monitoring for multi-instance production deployment.

Authentication: the Spring Boot auth service verifies BCrypt password hashes in MySQL and issues RSA-signed JWTs; every secured Java service validates issuer and
audience and derives roles from trusted `app_metadata`. Employee records are restricted by
subject. HR manages employees and payroll; administrators manage departments and deletion.

This is educational payroll arithmetic, not statutory payroll, a bank payment service, or
a production-ready HR system. No genuine salary or personal data should be entered in demos.
