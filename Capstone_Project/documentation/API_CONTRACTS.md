# API contract and expected access

Gateway base: `http://localhost:8080/api`. Use the JWT from this project’s login endpoint as
`Authorization: Bearer TOKEN`; use the short-lived signed user access token.

| API | Method | Allowed role | Payload / response |
|---|---|---|---|
| /auth/login | POST | Public | email, password; returns accessToken, expiresIn, user |
| /auth/users | GET | ADMIN | User IDs, emails, roles; no password hashes |
| /auth/users | POST | ADMIN | email, password, role |
| /me | GET | All signed-in | id, role |
| /employees | GET | All signed-in | Page, optional search/department/page/size/sort |
| /employees/{id} | GET | All signed-in | Employee; EMPLOYEE can read own only |
| /employees | POST | ADMIN, HR | employeeName, employeeNumber, email, department, designation, monthlyBaseSalary, ownerSubject (optional) |
| /employees/{id} | PUT | ADMIN, HR | Same employee input |
| /employees/{id} | DELETE | ADMIN | 204 |
| /departments | GET | All signed-in | Department array |
| /departments/{id} | GET | All signed-in | Department |
| /departments | POST | ADMIN | name |
| /departments/{id} | PUT | ADMIN | name |
| /departments/{id} | DELETE | ADMIN | 204 |
| /payroll | GET | All signed-in | Payroll array; EMPLOYEE own only |
| /payroll/{id} | GET | All signed-in | Payroll record; EMPLOYEE own only |
| /payroll | POST | ADMIN, HR | employeeId, payMonth (YYYY-MM), allowances, deductions |
| /payroll/{id} | PUT | ADMIN, HR | Same payroll input |
| /payroll/{id} | DELETE | ADMIN | 204 |
| /employees/department-lookup/{id} | GET | All signed-in | Department via OpenFeign; 503 fallback |

Payroll derives `baseSalary` and `ownerSubject` from the verified employee record and
returns `grossSalary` and `netSalary`. An employee must have a mapped account subject.
Repeated employee/month combinations return 409.
Standard status codes: 200/201/204 success, 400 validation, 401 missing/invalid JWT,
403 insufficient role, 404 missing data, 409 duplicate, 503 unavailable dependency.
