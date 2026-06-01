# Architecture

First PR Foundation is a **headless CMS** demo: Spring Boot API + PostgreSQL, Keycloak auth, MinIO assets, RabbitMQ events, and Next.js public/admin frontends.

## System context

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
        RMQ[RabbitMQ :5672]
        MH[Mailhog :8025]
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
    Worker -->|revalidate secret| Public
    Public --> MinIO
```

## Synchronous vs asynchronous paths

### Synchronous (command path)

User-facing writes complete in one HTTP request:

| Action | API | Database |
|--------|-----|----------|
| Create/update draft | Admin controller → service | Content tables |
| Publish | Service sets status + outbox row | Same transaction |
| Presign upload | Asset service | Optional metadata |
| Public read | Public controller | Published content only |

The API **never** sends email, writes audit rows, or calls Next.js revalidate during the publish request.

### Asynchronous (side effects)

```mermaid
flowchart TD
    A[Publish HTTP 200] --> B[outbox_events row]
    B --> C[OutboxRelay]
    C --> D[fpr.events exchange]
    D --> E[fpr.audit]
    D --> F[fpr.notifications]
    D --> G[fpr.revalidate]
    E --> H[(audit_events)]
    F --> I[Mailhog SMTP]
    G --> J[web-public /api/revalidate]
    E -.->|reject| DLQ[fpr.dlq]
    F -.->|reject| DLQ
    G -.->|reject| DLQ
```

See [ADR-002-event-driven.md](./ADR-002-event-driven.md) for outbox, idempotency, and DLQ rationale.

## Security

- **Public API** (`/api/v1/public/**`): no auth.
- **Admin API** (`/api/v1/admin/**`): OAuth2 resource server (Keycloak JWT).
- **RBAC**: method-level `@PreAuthorize` — [ADR-001-rbac.md](./ADR-001-rbac.md).

## Content model

Entities, fields, and lifecycle: [CONTENT_MODEL.md](./CONTENT_MODEL.md).

Domain events: [EVENT_CATALOG.md](./EVENT_CATALOG.md).

## Local services

| URL | Purpose |
|-----|---------|
| http://localhost:3000 | Public site |
| http://localhost:3001 | Admin portal |
| http://localhost:8080 | REST API + Swagger |
| http://localhost:8180 | Keycloak |
| http://localhost:9000 | MinIO S3 API |
| http://localhost:9001 | MinIO console |
| http://localhost:15672 | RabbitMQ management |
| http://localhost:8025 | Mailhog UI |

## Repository layout

| Path | Role |
|------|------|
| `api/` | Spring Boot REST API, Flyway, outbox relay |
| `worker/` | RabbitMQ consumers (audit, email, revalidate) |
| `web-admin/` | Authenticated CMS UI |
| `web-public/` | Public marketing site |
| `infra/` | Keycloak realm, MinIO CORS |
| `docs/` | ADRs, content model, event catalog |
