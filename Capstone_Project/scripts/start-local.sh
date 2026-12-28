#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${MYSQL_PASSWORD:?export MYSQL_PASSWORD}"
: "${MYSQL_ROOT_PASSWORD:?export MYSQL_ROOT_PASSWORD}"
: "${BOOTSTRAP_ADMIN_EMAIL:?export BOOTSTRAP_ADMIN_EMAIL}"
: "${BOOTSTRAP_ADMIN_PASSWORD:?export BOOTSTRAP_ADMIN_PASSWORD}"
if [[ "$BOOTSTRAP_ADMIN_PASSWORD" == replace-* || "$MYSQL_PASSWORD" == replace-* || "$MYSQL_ROOT_PASSWORD" == replace-* ]]; then echo "Replace example secrets first."; exit 1; fi
command -v docker >/dev/null
command -v mvn >/dev/null
if [[ ! -f keys/private.pem || ! -f keys/public.pem ]]; then scripts/create-jwt-keys.sh; fi
export JWT_PRIVATE_KEY="file:$PWD/keys/private.pem"
export JWT_PUBLIC_KEY="file:$PWD/keys/public.pem"
docker compose up -d --wait mysql kafka
cd Backend
mvn -B clean package
mkdir -p ../.run
pids=()
cleanup(){ for pid in "${pids[@]}"; do kill "$pid" 2>/dev/null || true; done; }
trap cleanup EXIT INT TERM
wait_ready(){ local url=$1; for _ in {1..90}; do if curl -fsS "$url" >/dev/null 2>&1; then return 0; fi; sleep 1; done; echo "Startup failed: $url. Check .run logs."; return 1; }
for module in eureka-server auth-service employee-service department-service payroll-service api-gateway; do
 java -jar "$module/target/$module-0.1.0-SNAPSHOT.jar" > "../.run/$module.log" 2>&1 &
 pids+=("$!")
 if [[ "$module" == eureka-server ]]; then wait_ready http://localhost:8761/actuator/health; fi
 if [[ "$module" == auth-service ]]; then wait_ready http://localhost:8084/auth/jwks; fi
done
wait_ready http://localhost:8080/actuator/health
echo "Services started; allow discovery registration to finish. Logs: .run/"
echo "Gateway: http://localhost:8080/api; Auth: http://localhost:8084/auth/jwks"
wait -n "${pids[@]}"
