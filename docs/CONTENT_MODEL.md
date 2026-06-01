# Content model

## Program

Headless CMS entity representing a community program page.

| Field | Type | Notes |
|-------|------|-------|
| `id` | UUID | Primary key |
| `slug` | string | Unique URL segment, lowercase kebab-case |
| `title` | string | Display title |
| `summary` | text | Short blurb for list cards |
| `body_md` | text | Markdown body (rendered on public site) |
| `status` | enum | `DRAFT`, `PUBLISHED`, `ARCHIVED` |
| `hero_asset_key` | string? | MinIO object key under bucket `fpr-assets` |
| `published_at` | timestamp? | Set when status becomes `PUBLISHED` |
| `created_at` | timestamp | Set on create |
| `updated_at` | timestamp | Updated on every save |

## Announcement

News item for homepage and `/news`.

| Field | Type | Notes |
|-------|------|-------|
| `id` | UUID | Primary key |
| `title` | string | Headline |
| `body_md` | text | Markdown body |
| `status` | enum | `DRAFT`, `PUBLISHED`, `ARCHIVED` |
| `pinned` | boolean | Pinned items sort first on public list |
| `published_at` | timestamp? | Set on publish |
| `created_at` | timestamp | Set on create |
| `updated_at` | timestamp | Updated on every save |

## FAQ

Frequently asked question, grouped by category.

| Field | Type | Notes |
|-------|------|-------|
| `id` | UUID | Primary key |
| `question` | string | Question text |
| `answer_md` | text | Markdown answer |
| `category` | string | Grouping label (e.g. Grants) |
| `sort_order` | int | Order within category |
| `created_at` | timestamp | Set on create |
| `updated_at` | timestamp | Updated on every save |

## Banner

Site-wide alert shown on homepage when active and within schedule.

| Field | Type | Notes |
|-------|------|-------|
| `id` | UUID | Primary key |
| `message` | string | Plain text message |
| `active` | boolean | Whether banner can display |
| `starts_at` | timestamp | Display window start (UTC) |
| `ends_at` | timestamp | Display window end (UTC) |
| `created_at` | timestamp | Set on create |
| `updated_at` | timestamp | Updated on every save |

## Audit event

Append-only audit log written by the **worker** (not the API) from domain events.

| Field | Type | Notes |
|-------|------|-------|
| `id` | UUID | Primary key |
| `event_id` | UUID | Source domain event id |
| `actor_sub` | string | Who triggered the change |
| `action` | string | e.g. `program.published` |
| `entity_type` | string | e.g. `program` |
| `entity_id` | UUID | Related entity |
| `occurred_at` | timestamp | When the event occurred |

## Publishing rules

Public API returns only rows where:

- `status = PUBLISHED` (programs and announcements)
- `published_at <= now()` (UTC)

Draft and archived content is visible only on admin endpoints. FAQs and banners use their own rules (FAQs are always public; banners require `active = true` and `starts_at <= now() <= ends_at`).

## Lifecycle and events

Mutating admin commands write an **outbox row in the same transaction** as the domain change. An API relay publishes to RabbitMQ; the worker consumes for audit, email, and cache revalidation. See [EVENT_CATALOG.md](./EVENT_CATALOG.md) and [ARCHITECTURE.md](./ARCHITECTURE.md).
