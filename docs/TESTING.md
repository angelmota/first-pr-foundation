# Testing

How to run automated tests at each layer of the stack. CI runs the same suites on every push and pull request to `main`.

## Test pyramid

Many fast unit and component tests at the base; fewer integration tests; a small set of full-stack E2E journeys at the top.

```mermaid
flowchart TB
    subgraph e2e [E2E — Playwright]
        E1[Public smoke + banner]
        E2[Admin login + publish flow]
        E3[RBAC + visual baselines]
    end

    subgraph integration [Integration]
        I1[API MockMvc + Testcontainers RabbitMQ]
        I2[Worker consumer slices]
        I3[Async handoff api ↔ worker]
    end

    subgraph unit [Unit & component]
        U1[API services, mappers, validation]
        U2[Worker idempotency, path resolver]
        U3[web-public Vitest + RTL + MSW]
        U4[web-admin Vitest + Keycloak mock]
    end

    e2e --> integration
    integration --> unit
```

## At a glance

| Layer | Directory | Command | Tests | Docker required |
|-------|-----------|---------|------:|-----------------|
| API | `api/` | `mvn verify` | ~178 | Only `RabbitDlqTopologyTest` |
| Worker | `worker/` | `mvn verify` | ~25 | No |
| Public site | `web-public/` | `npm test` | 50 | No |
| Admin site | `web-admin/` | `npm test` | 50 | No |
| E2E | `e2e/` | `npm test` | 9 | **Yes** — full Compose stack |
| Async integration | `scripts/` | `bash scripts/async-integration.sh` | — | **Yes** |

Counts are approximate; run the command in each row for the current total.

## Prerequisites

| Layer | Requirements |
|-------|----------------|
| API / worker | Java 21, Maven 3.9+ |
| Frontends | Node 20+, `npm ci` in each app directory |
| E2E | Docker Compose, Node 20+, Playwright browsers (`npm run install:browsers` in `e2e/`) |
| Load smoke (optional) | [k6](https://k6.io/) installed locally |

Spring profile **`test`** (API and worker) uses in-memory H2 and Flyway migrations — no Postgres container for `mvn verify`.

---

## API (`api/`)

```bash
cd api && mvn verify
```

**What it covers:** service-layer rules (publish, drafts, slugs), admin and public REST controllers, RBAC matrix, Bean Validation, transactional outbox, outbox relay, CORS, correlation IDs, actuator health, OpenAPI snapshot, RFC 9457 error shapes, secrets hygiene, and JPQL safety checks.

**Frameworks:** JUnit 5, MockMvc, `@SpringBootTest`, Testcontainers (RabbitMQ only).

**Shared utilities:** `support/JwtTestSupport`, `TestFixtures`, `TestSeedIds`.

**JaCoCo:** HTML report at `target/site/jacoco/index.html`. CI enforces **≥ 35% line coverage** on `org.firstprfoundation.service`.

Run a single test class:

```bash
cd api && mvn -Dtest=RbacIntegrationTest test
```

### RabbitMQ / outbox

| Test | Scope | Docker |
|------|-------|--------|
| `OutboxIntegrationTest` | Outbox row + catalog envelope/routing key after publish | No |
| `OutboxRelayTest` | Relay publishes via mocked `RabbitTemplate`, marks `published_at` | No |
| `OutboxRelayIntegrationTest` | Relay against real H2 outbox rows + mocked broker | No |
| `RabbitDlqTopologyTest` | DLQ wiring with Testcontainers RabbitMQ | **Yes** |

`OutboxRelay` is disabled under the `test` profile (`@Profile("!test")`); relay tests construct it manually.

`RabbitDlqTopologyTest` is the only API test that starts a broker container. When Docker is unavailable locally, the rest of `mvn verify` still runs; only this class fails.

### Cross-cutting

| Test | Coverage |
|------|----------|
| `CorrelationIdFilterTest` | MDC propagation + response header echo |
| `CorsConfigIntegrationTest` | OPTIONS preflight for public/admin origins |
| `ActuatorHealthIntegrationTest` | `/actuator/health` returns `UP` |
| `OpenApiIntegrationTest` / `OpenApiSnapshotTest` | Live spec + committed snapshot drift check |
| `ErrorResponseShapeIntegrationTest` | `{ detail, title, status }` on 4xx |
| `PersistenceQuerySafetyTest` | No native SQL; slug injection → 404 |
| `SecretsHygieneTest` | `.env` not tracked; no secrets in committed sources |

---

## Worker (`worker/`)

```bash
cd worker && mvn verify
```

**What it covers:** idempotency, event → audit action mapping, revalidate path resolution, envelope deserialization, and all three consumers (audit, notification, revalidate) plus a combined async slice.

**Framework:** JUnit 5, `@DataJpaTest` with H2. Rabbit and mail autoconfig are excluded; consumers are wired manually in `@BeforeEach`.

**Shared utilities:** `support/EventEnvelopeFactory`, `support/ConsumerTestSupport`.

| Test | Coverage |
|------|----------|
| `IdempotencyServiceTest` | Duplicate skip, per-consumer keys, null `eventId`, concurrency |
| `EventActionMapperTest` | Catalog event types → audit action strings |
| `RevalidatePathResolverTest` | Publish events → Next.js revalidate paths |
| `AuditConsumerIntegrationTest` | Audit row persistence, idempotency, malformed JSON |
| `NotificationConsumerIntegrationTest` | Email on publish, duplicate skip (mock mail) |
| `RevalidateConsumerIntegrationTest` | HTTP revalidate POST (MockWebServer) |
| `AsyncEventSliceIntegrationTest` | Audit + notification + revalidate in one flow |

Malformed JSON tests assert `IllegalArgumentException` (DLQ handoff per [ADR-002](./ADR-002-event-driven.md)).

**JaCoCo:** `target/site/jacoco/index.html`.

---

## Public site (`web-public/`)

```bash
cd web-public && npm ci && npm test
```

**What it covers:** API client, UI components (Logo, Panel, HeroCarousel, SiteBanner, MarkdownBody, etc.), page rendering, revalidate route handler, and accessibility (jest-axe + keyboard focus).

**Stack:** Vitest, React Testing Library, MSW 2.x, jest-axe.

MSW intercepts `fetch` to `http://localhost:8080`. Next.js `Link` and `notFound` are mocked in `src/test/mocks/next.tsx`. Async server components: await the default export, then render the returned JSX.

Watch mode: `npm run test:watch`.

---

## Admin site (`web-admin/`)

```bash
cd web-admin && npm ci && npm test
```

**What it covers:** validation limits, role helpers, API client, shell/navigation components, and page smoke tests for programs, announcements, FAQs, banners, and audit.

**Stack:** Vitest, React Testing Library, MSW.

Keycloak is mocked via `src/test/mocks/keycloak.tsx` with role fixtures (`programManagerKeycloak`, `commsEditorKeycloak`, `adminKeycloak`). Use `renderWithProviders(ui, { keycloak })` from `src/test/render.tsx`.

Watch mode: `npm run test:watch`.

---

## E2E (`e2e/`)

Full-stack Playwright tests against the Docker Compose stack (API, Keycloak, worker, web-public, web-admin).

```bash
docker compose up -d --wait
cd e2e && npm ci && npm run install:browsers && npm test
```

Or let Playwright start the stack:

```bash
cd e2e && E2E_START_STACK=true npm test
```

### Projects

| Project | Auth | Specs |
|---------|------|-------|
| `public` | none | `public-smoke`, `public-banner` |
| `admin` | `editor@fpr.demo` storage state | `admin-dashboard`, `publish-flow` |
| `admin-rbac` | inline login per test | `rbac` |

Dev users (password `demo`): `editor@fpr.demo`, `pm@fpr.demo`, `admin@fpr.demo`.

### Journeys

| Spec | Journey |
|------|---------|
| `public-smoke.spec.ts` | Homepage, programs list, program detail |
| `public-banner.spec.ts` | Active site banner |
| `admin-dashboard.spec.ts` | Keycloak login → dashboard |
| `publish-flow.spec.ts` | Create + publish announcement → public `/news` |
| `rbac.spec.ts` | Program manager nav excludes comms routes |
| `visual-public.spec.ts` | Homepage screenshot baseline |
| `visual-admin.spec.ts` | Admin dashboard screenshot baseline |

### URL overrides

```bash
PUBLIC_BASE_URL=http://localhost:3000 \
ADMIN_BASE_URL=http://localhost:3001 \
API_BASE_URL=http://localhost:8080 \
npm test
```

### Visual regression

Baselines live under `tests/*-snapshots/`. Dynamic regions (carousel, signed-in email) are masked; animations disabled.

```bash
cd e2e && npx playwright test visual-public visual-admin --update-snapshots
```

Report: `npx playwright show-report`.

---

## Full-stack async integration

In-process handoff (no Docker for `mvn verify`):

| Test | Module | Coverage |
|------|--------|----------|
| `OutboxWorkerHandoffIntegrationTest` | `api/` | Publish → outbox → relay sends catalog envelope |
| `AsyncEventSliceIntegrationTest` | `worker/` | Envelope → audit row, email, revalidate HTTP |

End-to-end with Docker Compose + Keycloak + RabbitMQ + worker:

```bash
docker compose up -d --wait
bash scripts/async-integration.sh
```

Also available as a manual GitHub Actions workflow: **Async integration** (`workflow_dispatch`).

---

## API contract

| Artifact | Purpose |
|----------|---------|
| `docs/openapi.yaml` | Committed OpenAPI snapshot |
| `OpenApiSnapshotTest` | Detects spec drift in `mvn verify` |
| `scripts/generate-api-types.sh` | Optional TS types → `web-admin/src/lib/generated/api-types.ts` |

Details: [CONTRACT.md](./CONTRACT.md).

Regenerate OpenAPI after API changes:

```bash
cd api && mvn -Dopenapi.update=true -Dtest=OpenApiSnapshotTest test
```

---

## Security & load (optional)

```bash
bash scripts/check-secrets.sh
cd api && mvn verify   # includes SecretsHygieneTest, PersistenceQuerySafetyTest, SpotBugs (non-blocking)

docker compose up -d --wait
k6 run scripts/load-smoke.js
```

| Control | Where |
|---------|--------|
| Dependabot | `.github/dependabot.yml` |
| `npm audit` + SpotBugs | CI `security` job (non-blocking) |
| Secrets hygiene | `scripts/check-secrets.sh`, `SecretsHygieneTest` |
| SQL injection guard | `PersistenceQuerySafetyTest` |
| Rate limiting | Out of scope — [SECURITY.md](./SECURITY.md) |

---

## CI

| Job | Trigger | Notes |
|-----|---------|-------|
| **CI** | push / PR to `main` | `mvn verify` (api, worker), frontend `npm test`, lint, build |
| **security** | same | `npm audit` (high, warn-only) + SpotBugs |
| **E2E** | same | Docker Compose + Playwright (`continue-on-error: true`) |
| **E2E workflow** | manual | Full Playwright suite |
| **Async integration** | manual | `scripts/async-integration.sh` |

Badge: [![CI](https://github.com/angelmota/first-pr-foundation/actions/workflows/ci.yml/badge.svg)](https://github.com/angelmota/first-pr-foundation/actions/workflows/ci.yml)

---

## Naming conventions

- **Java:** `methodName_condition_expectedOutcome` (e.g. `publisherCanPublishProgram`).
- **TypeScript:** `describe` / `it` behavior names (e.g. `programManagerCanManagePrograms_only`).
