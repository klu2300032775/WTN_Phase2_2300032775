#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${MYSQL_TEST_PASSWORD:?provide a disposable MySQL test user password}"
: "${MYSQL_TEST_USER:?provide a disposable MySQL test user}"
host=${MYSQL_TEST_HOST:-localhost}
port=${MYSQL_TEST_PORT:-3306}
# Each test schema must exist and be empty/disposable. Tests use create-drop.
for module in employee-monolith auth-service employee-service department-service payroll-service; do
 schema=${module//-/_}_test
 echo "Testing $module against $schema"
 SPRING_DATASOURCE_URL="jdbc:mysql://$host:$port/$schema" SPRING_DATASOURCE_USERNAME="$MYSQL_TEST_USER" SPRING_DATASOURCE_PASSWORD="$MYSQL_TEST_PASSWORD" PAYROLL_MYSQL_TEST=true mvn -B -f Backend/pom.xml -pl "$module" test
done
