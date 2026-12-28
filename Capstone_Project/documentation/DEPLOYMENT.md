# Deployment guide — Employee Management and Payroll System

## Hosting choice
Use one Linux VM with Docker Engine and Docker Compose v2 for the academic demonstration. The stack retains Java Spring Boot, MySQL 8.4, Kafka 3.9.1, Eureka, React and Angular. It does not replace the database with PostgreSQL or authentication with Supabase. Estimate at least 4 vCPU, 8 GB RAM and 40 GB disk to start; monitor actual usage and resize if needed. Billing and provider selection require the owner's approval.

## Configure
1. Clone/extract the complete source tree, then run all commands in `Capstone_Project/`.
2. Copy `.env.deploy.example` to `.env.deploy`. Choose unique database and bootstrap secrets. Set `APP_ORIGIN=https://payroll.example.com` and `ANGULAR_ORIGIN=https://angular-payroll.example.com` to two DNS names under your control. For a local Docker deployment the example HTTP localhost origins are acceptable; never use HTTP for an Internet-facing login.
3. Point both hostnames at the VM; permit inbound TCP 80/443, optionally UDP 443, and restrict SSH to the administrator. Do not publish MySQL, Kafka or Spring service ports.
4. Run `scripts/create-jwt-keys.sh`. The container runs as UID/GID 10001; on a rootful Linux Docker host, run `sudo chown -R 10001:10001 keys && sudo chmod 700 keys && sudo chmod 600 keys/private.pem && sudo chmod 644 keys/public.pem`. Rootless Docker requires an equivalent mapped ownership arrangement. Keep signing and database secrets out of Git. Retain private keys securely across restarts.
5. Inspect and start:
   ```bash
   docker compose --env-file .env.deploy -f compose.deploy.yml config --quiet
   docker compose --env-file .env.deploy -f compose.deploy.yml up -d --build --wait
   docker compose --env-file .env.deploy -f compose.deploy.yml ps
   ```
   First build may take several minutes. Caddy obtains trusted TLS certificates automatically when valid public DNS and inbound ports are available. Local Angular is at http://localhost:8088; use DNS hostnames for Internet hosting.
6. Open both sites and sign in with the private bootstrap administrator. Allow a short discovery warmup if gateway requests initially return 503. Use only fictional employee data for the academic demonstration.

## Verify after deployment
Run the browser checks against the deployed URLs from a trusted test host, with the test admin credentials kept out of shell history:
```bash
REACT_URL=https://payroll.example.com ANGULAR_URL=https://angular-payroll.example.com node tests/browser/live-e2e.cjs
```
Install the browser test dependency with `npm install --prefix tests/browser` and Chromium with `cd tests/browser && npx playwright install chromium`, then return to the Capstone_Project folder. Set CHROME_BIN if using a separately installed Chrome binary. The script creates fictional records, so use a demo/test database. Check container health and that the reverse proxy's TLS certificate is trusted.

## Optional academic monolith
`docker compose --env-file .env.deploy -f compose.deploy.yml --profile lab up -d --build employee-monolith`. It binds port 8090 only to VM loopback; it is not an authenticated production service.

## Operations
- Back up the MySQL volumes via a database-aware backup, and retain the signing key separately. Validate restoration before using actual data.
- The configuration is single-node, not high availability; Kafka has replication factor one.
- Avoid `docker compose down -v` unless intentionally deleting all database and Kafka volumes.
- Do not enable real payroll data or financial processing without appropriate privacy/security review, backups and legal/payroll validations.

## Verification status
Docker is unavailable in the current execution environment. Compose YAML and service dependencies were parsed locally, but container builds, Caddy certificate issuance and cloud hosting have not been executed. Runtime local verification uses standalone official MySQL/Kafka and Spring Boot jars. No cloud provider account or billing was created.
