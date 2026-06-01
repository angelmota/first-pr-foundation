# Event catalog — Phase 2

Domain events flow: **API command → outbox row (same transaction) → relay → RabbitMQ → worker consumers**.

## Envelope schema

All messages on exchange `fpr.events` use this JSON envelope (stored in `outbox_events.payload` and published as the message body):

| Field | Type | Description |
|-------|------|-------------|
| `eventId` | UUID | Unique idempotency key |
| `type` | string | Event type (see below) |
| `version` | int | Payload schema version (`1`) |
| `occurredAt` | ISO-8601 instant | When the domain change happened |
| `aggregateType` | string | e.g. `program`, `announcement`, `faq`, `banner` |
| `aggregateId` | UUID | Entity primary key |
| `actorSub` | string | Keycloak subject from JWT (or `system`) |
| `correlationId` | string | Request correlation id from `X-Correlation-Id` |
| `payload` | object | Type-specific fields |

## Exchange and queues

| Resource | Name | Notes |
|----------|------|-------|
| Exchange | `fpr.events` | Durable topic exchange |
| Queue | `fpr.audit` | Binding: `content.#` |
| Queue | `fpr.notifications` | Binding: `content.*.published` |
| Queue | `fpr.revalidate` | Binding: `content.*.published` |

Routing key equals `type` (e.g. `content.program.published`).

## Event types

### Programs

| Type | When | Payload fields |
|------|------|----------------|
| `content.program.created` | Admin create | `slug`, `title`, `status` |
| `content.program.updated` | Admin update | `slug`, `title`, `status` |
| `content.program.published` | Admin publish | `slug`, `title`, `status` |
| `asset.upload.confirmed` | Hero key attached | `slug`, `title`, `heroAssetKey` |

### Announcements

| Type | When | Payload fields |
|------|------|----------------|
| `content.announcement.created` | Admin create | `title`, `pinned` |
| `content.announcement.updated` | Admin update | `title`, `pinned` |
| `content.announcement.published` | Admin publish | `title`, `pinned` |

### FAQs

| Type | When | Payload fields |
|------|------|----------------|
| `content.faq.created` | Admin create | `question`, `category` |
| `content.faq.updated` | Admin update | `question`, `category` |
| `content.faq.deleted` | Admin delete | `question`, `category` |

### Banners

| Type | When | Payload fields |
|------|------|----------------|
| `content.banner.created` | Admin create | `message`, `active` |
| `content.banner.updated` | Admin update | `message`, `active` |
| `content.banner.activated` | Banner set active | `message`, `active` |
| `content.banner.deactivated` | Banner set inactive | `message`, `active` |

## Consumers (worker)

| Consumer | Queue | Behavior |
|----------|-------|----------|
| Audit | `fpr.audit` | Maps event type → `audit_events` row; idempotent on `eventId` |
| Notification | `fpr.notifications` | Sends email via Mailhog on `content.*.published` |
| Revalidate | `fpr.revalidate` | `POST /api/revalidate` on public site with path list |

## Idempotency

Worker writes `(event_id, consumer_name)` to `processed_events` before side effects. Retries skip already-processed events.
