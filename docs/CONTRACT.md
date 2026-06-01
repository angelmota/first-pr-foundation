# API contract

How clients should interpret the First PR Foundation REST API. The live spec is exported to [openapi.yaml](./openapi.yaml).

## OpenAPI snapshot

| Artifact | Purpose |
|----------|---------|
| `docs/openapi.yaml` | Committed snapshot (YAML) |
| `docs/openapi.json` | Same spec in JSON (optional tooling) |
| `OpenApiSnapshotTest` | Fails CI when runtime spec drifts from the snapshot |

Regenerate after intentional API changes:

```bash
# In-process (no Docker)
cd api && mvn -Dopenapi.update=true -Dtest=OpenApiSnapshotTest test

# From a running stack
bash scripts/export-openapi.sh
```

Optional TypeScript types for frontends:

```bash
bash scripts/generate-api-types.sh
```

## Error responses

All handled 4xx errors return [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457) via Spring `ProblemDetail`:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Program not found: missing-slug"
}
```

| Status | Typical cause | `detail` example |
|--------|---------------|------------------|
| 400 | Validation or illegal state | Field errors joined; banner date range |
| 401 | Missing/invalid JWT on admin routes | Bearer token error message |
| 403 | Insufficient role | `"Access denied"` |
| 404 | Missing entity | `"Program not found: …"` |
| 409 | Unique constraint | `"Program slug already exists: …"` |

Integration coverage: `ErrorResponseShapeIntegrationTest`.

## Audit pagination

`GET /api/v1/admin/audit-events` returns a Spring Data `Page`:

| Field | Type | Notes |
|-------|------|-------|
| `content` | array | Newest first (`occurredAt` desc) |
| `totalElements` | number | Total rows |
| `totalPages` | number | Derived from `size` |
| `number` | number | Zero-based page index |
| `size` | number | Page size (default 20) |

Query params: `page` (0-based), `size`. Pages beyond the last return an empty `content` array with unchanged `totalElements`. Admin role required.

Integration coverage: `AdminAuditControllerTest`.

## Client validation parity

Admin UI field limits mirror `ValidationLimits` on the API (see `web-admin/src/lib/validation.test.ts`).
