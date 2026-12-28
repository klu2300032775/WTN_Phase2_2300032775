FROM node:22-bookworm-slim AS react
WORKDIR /app
COPY Frontend/react-app/package*.json ./
RUN npm ci
COPY Frontend/react-app/ ./
ENV VITE_API_BASE_URL=/api
RUN npm run build
FROM node:22-bookworm-slim AS angular
WORKDIR /app
COPY Frontend/angular-app/package*.json ./
RUN npm ci
COPY Frontend/angular-app/ ./
RUN printf '{"apiBase":"/api"}\n' > src/config.json && npm run build
FROM caddy:2-alpine
COPY --from=react /app/dist /srv/react
COPY --from=angular /app/dist/payroll/browser /srv/angular
COPY infrastructure/deploy/Caddyfile /etc/caddy/Caddyfile
