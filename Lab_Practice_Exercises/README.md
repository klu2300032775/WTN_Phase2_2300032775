# WTN Phase 2 — Lab Practice Exercises

The original course examples use student/course/marks entities. These completed exercises adapt those concepts to the assigned Employee Management and Payroll System domain. The folders below contain actual source files and, where applicable, manifests and tests. They are submission snapshots of the lab implementations; the integrated application in Capstone_Project remains the canonical runnable capstone. No duplicate servers are required.

## Course topic index

| Course topic | Source folder / file |
|---|---|
| Spring REST API fundamentals | [Spring_Boot/employee-monolith](Spring_Boot/employee-monolith) — EmployeeController, EmployeeService |
| Spring Data JPA and database | [Spring_Boot](Spring_Boot), [MySQL](MySQL) |
| Advanced JPA, pagination, entity relations, JPQL | Spring_Boot — EmployeeRepository, Address, Department, TrainingProgram |
| Exception handling and REST validation | Spring_Boot — ApiErrors and custom exceptions |
| Spring testing and mocking | Spring_Boot — src/test |
| OpenAPI documentation | Spring_Boot — springdoc and controller annotations |
| Monolith and independent services | [Spring_Boot](Spring_Boot), [Microservices](Microservices) |
| Eureka and OpenFeign | Microservices — eureka-server, DepartmentClient, EmployeeClient |
| Spring Cloud Gateway | Microservices — api-gateway |
| Resilience4J | Microservices — DepartmentLookupController |
| Kafka | Microservices — EmployeeOutboxPublisher and EmployeeEventListener |
| GenAI backend evaluation | [GenAI](GenAI/README.md) |
| React setup, JSX, components, props, state | [React](React) — src/ReactLab.tsx and main.tsx |
| Events, refs, lifecycle, forms | React — ReactLab.tsx |
| HOC and render props | React — ReactLab.tsx |
| Context, router, protected routes, REST API | React — main.tsx and config.ts |
| Node.js HTTP, filesystem and streams | [NodeJS](NodeJS) |
| TypeScript fundamentals, classes, interfaces | [TypeScript](TypeScript/employees.ts) |
| Angular CLI, components and binding | [Angular](Angular) — src/app/angular-lab.ts and app.ts |
| Directives, pipes, communication, lifecycle | Angular — angular-lab.ts |
| Dependency injection, routing, HTTP | Angular — app.ts |
| Angular forms, Material, CRUD | Angular — app.ts and angular-lab.ts |

The course document recommends day-wise submissions; this thematic index maps the completed integrated programs to its topics without creating empty day directories or claiming a separate execution for every exercise.

## Run and demonstrate

- **Spring Boot:** From this folder, `mvn -f Spring_Boot/pom.xml test`. For live demonstrations, run the capstone MySQL setup and export its .env variables, then `mvn -f Spring_Boot/pom.xml -pl employee-monolith spring-boot:run`. Swagger UI port 8090. Do not run both monolith copies at once.
- **Microservices:** `mvn -f Microservices/pom.xml test`. Use the capstone runbook for real MySQL, Kafka, Eureka and gateway integration. The service code is included here for inspection and testing.
- **React:** `cd React && npm ci && npm run dev`; open http://localhost:5173/lab. Full API operations use the capstone server; sign in if required.
- **Angular:** `cd Angular && npm ci && npm start`; open http://localhost:4200/lab. Full API operations use the capstone server; sign in if required.
- **Node.js:** `node --test NodeJS/payroll-report.test.mjs`.
- **TypeScript:** `npx --package typescript tsc TypeScript/employees.ts --target ES2022 --outDir /tmp/wtn-ts && node /tmp/wtn-ts/employees.js`.
- **MySQL:** see [database setup](../Capstone_Project/Database/README.md).
- **GenAI:** see the prompt, analysis and validation write-up.

[Prior test report](../Capstone_Project/documentation/TEST_REPORT.md) and [screenshots](../Capstone_Project/documentation/evidence/browser/) show actual integrated application verification. They are not individual screenshots for every lab.
