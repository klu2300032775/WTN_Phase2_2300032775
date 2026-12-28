# MySQL database

The application uses MySQL 8.4. The local and deployment Compose files mount `init.sql` into MySQL initialization. It creates employeedb, departmentdb, payrolldb, monolithdb and authdb and grants the configured application user access. Spring Data JPA manages the application tables.

From Capstone_Project, copy .env.example to .env, replace all password placeholders, then use `docker compose up -d --wait mysql`. On a pre-existing MySQL volume, initialization scripts do not automatically re-run; inspect the schemas and apply the initialization SQL if needed. Do not remove a data volume to force initialization.

`lab-queries.sql` contains sample read-only queries to run after the services create their tables. Use fictional data and keep credentials private. See [setup](../README.md).
