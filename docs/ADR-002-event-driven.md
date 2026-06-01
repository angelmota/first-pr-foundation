# ADR-002: Event-driven architecture

## Status

Accepted — Phase 2 (foundation), hardened in Phase 3

## Context

Publishing content triggers side effects: audit trail, email notification, and Next.js cache revalidation. These must not block the synchronous HTTP response. We use a transactional **outbox** plus RabbitMQ and a separate **worker** service.

## Decision

### Flow

1. Admin calls publish (or other write that emits an event).
2. API updates domain state and inserts a row into `outbox_events` in the **same database transaction**.
3. HTTP response returns immediately.
4. `OutboxRelay` (scheduled, API process) reads unpublished rows and publishes to RabbitMQ topic exchange `fpr.events`.
5. Worker consumers (`audit`, `notifications`, `revalidate`) process messages **at least once**.
6. Each consumer uses `processed_events` (composite key `event_id` + `consumer_name`) for **idempotency**.

```mermaid
sequenceDiagram
    participant Admin
    participant API
    participant DB
    participant Relay
    participant RabbitMQ
    participant Worker
    participant Mailhog
    participant Next

    Admin->>API: POST publish
    API->>DB: UPDATE content + INSERT outbox
    API-->>Admin: 200 OK
    Relay->>DB: SELECT unpublished outbox
    Relay->>RabbitMQ: publish (routing key = event type)
    Relay->>DB: SET published_at (after broker accept)
    RabbitMQ->>Worker: deliver to queues
    Worker->>DB: idempotent audit row
    Worker->>Mailhog: SMTP notification
    Worker->>Next: POST /api/revalidate
```

### Reliability choices

| Concern | Approach |
|---------|----------|
| Lost events on crash | Outbox in same TX as domain write |
| Duplicate delivery | Consumer idempotency table |
| Broker temporarily down | Relay logs failure, retries on next poll; `published_at` set only after successful publish |
| Poison messages | Consumer queues use DLX → `fpr.dlx` / `fpr.dlq` |

### Routing

| Queue | Binding | Purpose |
|-------|---------|---------|
| `fpr.audit` | `content.#` | All content lifecycle events → `audit_events` |
| `fpr.notifications` | `content.*.published` | Email on publish |
| `fpr.revalidate` | `content.*.published` | ISR revalidation webhook |
| `fpr.dlq` | DLX from consumer queues | Failed / rejected messages |

Event types and payloads: [EVENT_CATALOG.md](./EVENT_CATALOG.md).

### Outbox relay

- `@Scheduled` with configurable delay (`fpr.outbox.relay-delay-ms`, default 2s).
- On publish failure: log warning, leave row unpublished for retry.
- No duplicate broker publish for the same outbox row once `published_at` is set.

## Consequences

- Audit rows are **never** written synchronously in the API; only the worker creates them.
- Email and revalidation may lag a few seconds after publish — expected and documented in admin UI.
- Operators can inspect `fpr.dlq` in RabbitMQ management UI when a consumer repeatedly fails.
- Integration tests: `OutboxIntegrationTest`, `RabbitDlqTopologyTest` (Testcontainers), worker `IdempotencyServiceTest`.

## References

- Topology: `api/.../RabbitTopologyConfig.java`
- Relay: `api/.../OutboxRelay.java`
- Consumers: `worker/.../consumer/`
- Architecture overview: [ARCHITECTURE.md](./ARCHITECTURE.md)
