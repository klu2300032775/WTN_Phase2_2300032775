# Wipro TalentNext daily lab mapping — Employee Management and Payroll System
The supplied student-management examples are adapted to the approved employee/payroll domain.
Use the indicated files, then capture screenshots after running the specific exercise.

| Source exercise | Implementation evidence |
|---|---|
| Spring REST CRUD | Backend/employee-monolith EmployeeController, EmployeeApiTest |
| Spring Data JPA | EmployeeRepository; Database/init.sql |
| JPA advanced | JPQL search, pagination, eager training relationships, Address, Department, LabCatalogController |
| Exceptions & validation | EmployeeNotFoundException, DuplicateEmployeeException, InvalidSalaryException, ApiErrors, Jakarta validation |
| Testing & mocking | EmployeeServiceTest, EmployeeApiTest |
| OpenAPI | springdoc dependency, operation tags, /swagger-ui.html |
| Monolith | employee-monolith + catalog and payroll preview |
| Microservices | employee-service, department-service, payroll-service |
| Eureka and Feign | eureka-server, DepartmentClient, EmployeeClient |
| Gateway | api-gateway and GatewayApiTest |
| Circuit breaker | DepartmentLookupController, resilience config, fallback test |
| Kafka | EmployeeOutboxPublisher, EmployeeEventListener, docker-compose.yml |
| GenAI | GENAI_LAB.md |
| React introductory components & JSX | Frontend/react-app/src/ReactLab.tsx |
| React props/state | EmployeeCard, counter, calculator, search |
| React events/ref/lifecycle | ReactLab class and hook examples |
| React forms | controlled form, uncontrolled note ref |
| HOC/render props | withLogger, SearchProvider |
| Context/routing | main.tsx session provider and nested/dynamic routes |
| NodeJS | ../Lab_Practice_Exercises/NodeJS/payroll-report.mjs and test |
| React API integration | main.tsx resource workflows, config.ts |
| TypeScript fundamentals | ../Lab_Practice_Exercises/TypeScript/employees.ts |
| Angular CLI & components | Frontend/angular-app |
| Angular binding & pipes | employee-card and AngularLab |
| Directives | @if/@for/@switch, ngClass/ngStyle, pipes; legacy structural directives are equivalent concepts |
| Angular communication/lifecycle | AngularLab LabCard input/output and hooks |
| Angular service/DI | EmployeeService, AuthService |
| Angular routing/HTTP | app.ts routes, interceptor, HttpClient |
| Angular forms | reactive employee form; template-driven record and lab forms |
| Angular Material | toolbar/sidenav/table/paginator/sort/formfield/input/button/dialog |
| Capstone | README, ARCHITECTURE, Postman, SQL, test report |

## Demonstration script
1. Start MySQL/Kafka, Eureka, auth and business services and Gateway using the runbook.
2. Sign in as admin, create fictional HR and Employee accounts, a fictional department and employee mapped to the employee account UUID.
3. Sign in as HR, create payroll for that employee; verify arithmetic and owner.
4. Sign in as employee, show only own records; demonstrate forbidden writes.
5. Confirm Kafka notification, simulate department service outage, verify fallback.
6. Open Swagger, Postman, Eureka and test output; capture genuine screenshots.
7. Present the source tree, architecture, SQL, testing and documented limitations.
