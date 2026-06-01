# Security notes (local dev)

This document summarizes security choices for the **First PR Foundation** portfolio demo. It is not a production hardening guide.

## Secrets and configuration

| Item | Where it lives | Browser exposed? |
|------|----------------|------------------|
| `.env` | Gitignored; copy from `.env.example` | No |
| `REVALIDATE_SECRET` | `web-public` server env + `worker` only | **No** — not prefixed with `NEXT_PUBLIC_` |
| DB / RabbitMQ / MinIO passwords | Docker Compose env → API/worker | No |
| Keycloak dev users | Realm import + README | Passwords are demo-only |

**Checked:** no `NEXT_PUBLIC_*` variable carries `REVALIDATE_SECRET` or other shared secrets. Admin and public Next apps only expose API and Keycloak URLs to the browser.

## CORS

Spring API CORS is configured in `CorsConfig` using `fpr.cors.allowed-origins`:

- Default: `http://localhost:3000` (public), `http://localhost:3001` (admin)
- Applies to `/api/**` only
- Credentials allowed (required for JWT from admin SPA)

MinIO bucket CORS for browser PUT uploads: `infra/minio/cors.xml` (localhost origins only).

## Authentication and authorization

- **Public API** (`/api/v1/public/**`): no auth.
- **Admin API** (`/api/v1/admin/**`): Keycloak JWT + `@PreAuthorize` role checks — see [ADR-001-rbac.md](./ADR-001-rbac.md).
- **Revalidate webhook** (`web-public` `/api/revalidate`): `X-Revalidate-Secret` header; worker holds the secret server-side.

## Validation

- Write requests use `@Valid` on DTOs with Jakarta Bean Validation (`@NotBlank`, `@Size`, `@Pattern`, etc.).
- Invalid input returns HTTP **400** with a Problem Detail body (`ApiExceptionHandler`).
- Admin UI mirrors key limits in `web-admin/src/lib/validation.ts` for immediate feedback.

## Dev defaults

Passwords in `.env.example` and Keycloak realm import (`demo`, `fpr_dev_change_me`, etc.) are **intentional for local Docker only**. Do not reuse in production.

## OpenAPI

Interactive docs at http://localhost:8080/swagger-ui.html document all REST endpoints. Admin routes show the `bearer-jwt` security scheme.

## Rate limiting

**Out of scope** for this portfolio demo. A production deployment would add gateway- or app-level throttling (e.g. Bucket4j, API gateway WAF) on public and admin routes.

## Dependency and static analysis

| Control | Where |
|---------|--------|
| Dependabot | `.github/dependabot.yml` — Maven, npm, GitHub Actions |
| `npm audit` | CI `security` job (high severity, warn-only) |
| SpotBugs | `api/pom.xml` — runs on `mvn verify`, non-blocking |
| Secrets hygiene | `scripts/check-secrets.sh` + `SecretsHygieneTest` |

## SQL injection

Repositories use Spring Data JPA with **parameterized JPQL** (`@Param` bindings). No `nativeQuery` or string-concatenated SQL in `org.firstprfoundation.domain`. See `PersistenceQuerySafetyTest`.

## Load testing (optional)

k6 smoke script for public program listing:

```bash
docker compose up -d --wait
k6 run scripts/load-smoke.js
```
