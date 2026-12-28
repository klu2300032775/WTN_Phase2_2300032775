# MySQL / Spring Security JWT authentication
The separate auth-service runs on port 8084 and stores user accounts in MySQL authdb. Spring Security
authenticates BCrypt hashes and issues a 30-minute RSA-signed JWT. The public JWKS is served at
`/auth/jwks`, and Gateway plus all business services validate the signature, issuer, audience and expiry.
The private signing key is never distributed.

## First launch
1. Fill in .env using .env.example, choose a private bootstrap administrator email/password
   (at least 12 characters, maximum 72 UTF-8 bytes) and unique MySQL passwords. Never commit these.
2. From the root run `scripts/create-jwt-keys.sh` once (or the start script generates them).
3. Set the private key file permissions for only the authorized operator. Keep the keys between restarts.
4. Export the environment variables and run `scripts/start-local.sh` on Linux/macOS.
5. Sign in from the React or Angular frontend using the bootstrap administrator.
   The bootstrap creates the first administrator only when the account table is empty. It does not overwrite existing accounts.
6. In User accounts, create an HR user and an EMPLOYEE user. Link the latter's account UUID to the matching
   fictional employee record through the employee form. No public registration is exposed.
7. Verify ADMIN/HR/EMPLOYEE capabilities using the Postman collection and smoke-live.sh.

Frontend keeps JWTs in memory only; refresh requires sign-in. Sign-out clears client state; already-issued
tokens expire after 30 minutes. For deployment, use HTTPS, add rate limits and audit logging, key rotation,
password recovery and immediate token revocation as appropriate. This is a development lab, not a production
identity system. Do not employ genuine payroll information or passwords.
