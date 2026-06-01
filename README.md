# First PR Foundation

[![CI](https://github.com/angelmota/first-pr-foundation/actions/workflows/ci.yml/badge.svg)](https://github.com/angelmota/first-pr-foundation/actions/workflows/ci.yml)
[![Tests](https://img.shields.io/badge/tests-300%2B-brightgreen)](./docs/TESTING.md)
[![JaCoCo](https://img.shields.io/badge/service%20coverage-≥35%25-blue)](./docs/TESTING.md#api-api)

*Supporting community programs through grants, partnerships, and public education.*

Portfolio demo of a **headless CMS**: staff publish programs, news, FAQs, and site banners through an admin portal; the public marketing site reads the same REST API. Built with Spring Boot, PostgreSQL, Next.js, Keycloak, MinIO, and RabbitMQ.

> **Disclaimer:** First PR Foundation is a fictional organization. All content, people, and metrics are synthetic. Not affiliated with any real nonprofit.

## Demo

Screenshots from the local Docker stack. Expand a section to browse.

<details>
<summary><strong>Public site</strong> · 6 screens</summary>
<br />

**Homepage — hero & impact stats**

<img src="./demo/public-site-1.png" alt="Public homepage with hero carousel and impact statistics" width="800" />

**Program showcase**

<img src="./demo/public-site-2.png" alt="Public homepage program showcase grid" width="800" />

**News highlight & CTA band**

<img src="./demo/public-site-3.png" alt="Public homepage news highlight and call-to-action band" width="800" />

**Programs listing**

<img src="./demo/public-site-4.png" alt="Public programs listing page" width="800" />

**News**

<img src="./demo/public-site-5.png" alt="Public news page with announcements" width="800" />

**FAQ**

<img src="./demo/public-site-6.png" alt="Public FAQ page grouped by category" width="800" />

</details>

<details>
<summary><strong>Admin portal</strong> · 3 screens</summary>
<br />

**Dashboard**

<img src="./demo/admin-site-1.png" alt="Admin dashboard with signed-in user and quick links" width="800" />

**Programs**

<img src="./demo/admin-site-2.png" alt="Admin programs table with draft and published status" width="800" />

**New program**

<img src="./demo/admin-site-3.png" alt="Admin new program form with Markdown body field" width="800" />

</details>

<details>
<summary><strong>Authentication</strong> · Keycloak</summary>
<br />

**Sign in**

<img src="./demo/keycloak.png" alt="Keycloak sign-in page for the admin portal" width="800" />

</details>

## Features

- **Headless CMS** — Programs (with hero images), announcements, FAQs, and active site banners
- **Role-based access** — Keycloak JWT + `@PreAuthorize` on admin APIs; nav and actions gated in the admin UI
- **Event-driven side effects** — Transactional outbox → RabbitMQ → worker (audit log, email via Mailhog, Next.js cache revalidation)
- **Dead-letter queue** — Failed consumer messages route to `fpr.dlq` for inspection
- **Public site** — Nonprofit-style marketing layout (hero carousel, impact stats, program showcase, news, CTA band)
- **Admin portal** — Teal-branded CMS UI aligned with the public site design system
- **Local dev stack** — Full Docker Compose environment with seed data and demo users
- **CI** — GitHub Actions runs API/worker tests and Next.js builds on push and PR

## Quick start

```bash
cp .env.example .env
docker compose up --build
```

First startup may take a few minutes while images build and Keycloak imports the dev realm.

| URL | Service |
|-----|---------|
| http://localhost:3000 | Public site |
| http://localhost:3001 | Admin portal (login required) |
| http://localhost:8080/swagger-ui.html | API docs (OpenAPI) |
| http://localhost:8080/actuator/health | API health |
| http://localhost:8180 | Keycloak admin (dev) |
| http://localhost:9000 | MinIO S3 API |
| http://localhost:9001 | MinIO console |
| http://localhost:15672 | RabbitMQ management UI |
| http://localhost:8025 | Mailhog (dev email inbox) |

### Application architecture

```mermaid
flowchart LR
    subgraph clients [Clients]
        Admin[web-admin :3001]
        Public[web-public :3000]
    end

    subgraph platform [Docker Compose]
        API[api :8080]
        Worker[worker]
        PG[(PostgreSQL)]
        KC[Keycloak :8180]
        MinIO[MinIO :9000]
        RMQ[RabbitMQ]
        MH[Mailhog]
    end

    Admin -->|JWT| API
    Public -->|REST read| API
    Admin --> KC
    API --> PG
    API --> MinIO
    API --> RMQ
    Worker --> RMQ
    Worker --> PG
    Worker --> MH
    Worker -->|revalidate| Public
    Public --> MinIO
```

### Dev users (local only)

All passwords are `demo` — **do not use outside local Docker.**

| Email | Roles |
|-------|-------|
| `pm@fpr.demo` | program_manager, publisher |
| `editor@fpr.demo` | comms_editor, publisher |
| `admin@fpr.demo` | admin (+ all roles) |

Keycloak master admin (container config): `admin` / `admin`  
RabbitMQ UI: `fpr` / `fpr_dev_change_me` (from `.env.example`)

## Architecture

Publishing content returns immediately from the API. Side effects run asynchronously:

1. API writes domain state + **outbox row** in one transaction.
2. **Outbox relay** publishes to RabbitMQ (`fpr.events`).
3. **Worker** consumers handle audit logging, email (Mailhog), and Next.js cache revalidation.

```mermaid
flowchart LR
    Admin --> API
    API --> DB[(PostgreSQL)]
    API --> Outbox[outbox relay]
    Outbox --> RMQ[RabbitMQ]
    RMQ --> Worker
    Worker --> Audit[(audit_events)]
    Worker --> Mailhog
    Worker --> Public[web-public revalidate]
```

Full system diagram and service map: [docs/ARCHITECTURE.md](./docs/ARCHITECTURE.md)

## Roles and permissions

| Capability | program_manager | comms_editor | publisher | admin |
|------------|:---------------:|:------------:|:---------:|:-----:|
| CRUD programs | ✓ | | | ✓ |
| Upload assets | ✓ | | | ✓ |
| CRUD announcements / FAQs / banners | | ✓ | | ✓ |
| Publish content | | | ✓ | ✓ |
| Delete FAQ | | | | ✓ |
| Read audit log | | | | ✓ |

Details: [docs/ADR-001-rbac.md](./docs/ADR-001-rbac.md)

## Stack

| Component | Technology |
|-----------|------------|
| **api** | Spring Boot 3.3, Java 21, OAuth2 resource server, Flyway, OpenAPI, outbox relay |
| **worker** | RabbitMQ consumers (audit, notifications, revalidate) |
| **web-public** / **web-admin** | Next.js 14 App Router, TypeScript, Tailwind |
| **Infrastructure** | PostgreSQL, Keycloak, MinIO, RabbitMQ, Mailhog (Docker Compose) |

## Repository layout

| Path | Role |
|------|------|
| `api/` | Spring Boot REST API, Flyway migrations, outbox relay |
| `worker/` | RabbitMQ consumers |
| `web-admin/` | Authenticated CMS UI |
| `web-public/` | Public marketing site |
| `infra/` | Keycloak realm, MinIO CORS, Postgres init |
| `docs/` | Architecture, ADRs, content model, event catalog, security notes |
| `scripts/` | Local build helpers |
| `e2e/` | Playwright smoke tests |

## Documentation

| Doc | Description |
|-----|-------------|
| [docs/ARCHITECTURE.md](./docs/ARCHITECTURE.md) | System overview and data flows |
| [docs/CONTENT_MODEL.md](./docs/CONTENT_MODEL.md) | Entities, fields, lifecycle |
| [docs/EVENT_CATALOG.md](./docs/EVENT_CATALOG.md) | Domain events and payloads |
| [docs/ADR-001-rbac.md](./docs/ADR-001-rbac.md) | Role-based access control |
| [docs/ADR-002-event-driven.md](./docs/ADR-002-event-driven.md) | Outbox, idempotency, DLQ |
| [docs/SECURITY.md](./docs/SECURITY.md) | Local dev security notes |
| [docs/TESTING.md](./docs/TESTING.md) | How to run tests at each layer of the stack |
| [docs/CONTRACT.md](./docs/CONTRACT.md) | OpenAPI snapshot, error shape, pagination |

## Testing

Automated tests span the full stack — **300+** tests across API, worker, both Next.js apps, and Playwright E2E. CI runs on every push and pull request.

```mermaid
flowchart TB
    subgraph top [E2E — few, slow]
        PW[Playwright journeys]
    end
    subgraph mid [Integration — some]
        INT[MockMvc · Testcontainers · consumer slices]
    end
    subgraph base [Unit & component — many]
        UNIT[JUnit · Vitest · RTL · MSW]
    end
    top --> mid --> base
```

| Layer | Framework | What is verified |
|-------|-----------|------------------|
| **api/** | JUnit 5, MockMvc, Testcontainers | RBAC, CRUD, outbox, validation, OpenAPI contract |
| **worker/** | JUnit 5, `@DataJpaTest` | Audit, email, revalidate consumers; idempotency |
| **web-public/** | Vitest, RTL, MSW, jest-axe | Components, pages, revalidate route, a11y |
| **web-admin/** | Vitest, RTL, MSW, Keycloak mock | Roles, validation, admin pages |
| **e2e/** | Playwright | Public smoke, admin login, publish → public, RBAC, visuals |

**Commands, profiles, and Docker requirements:** [docs/TESTING.md](./docs/TESTING.md)

## License

All rights reserved — portfolio demo, not licensed for reuse. See [LICENSE](./LICENSE).
