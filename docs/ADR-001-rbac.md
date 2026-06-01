# ADR-001: Role-based access control (RBAC)

## Status

Accepted — Phase 3

## Context

The admin API is protected by Keycloak JWTs. Realm roles map to Spring Security authorities as `ROLE_<name>`. We need explicit authorization beyond “any authenticated user” so program managers, communications editors, publishers, and admins have distinct capabilities suitable for a portfolio demo.

## Decision

Enforce authorization with `@PreAuthorize` on admin controllers. Keycloak remains the source of truth for role assignment; the API enforces the matrix below.

### Role matrix

| Capability | program_manager | comms_editor | publisher | admin |
|------------|:---------------:|:------------:|:---------:|:-----:|
| CRUD programs (draft) | ✓ | | | ✓ |
| Upload / attach hero assets | ✓ | | | ✓ |
| CRUD announcements | | ✓ | | ✓ |
| CRUD FAQs | | ✓ | | ✓ |
| CRUD banners | | ✓ | | ✓ |
| Publish any content type | | | ✓ | ✓ |
| Delete FAQ | | | | ✓ |
| Read audit log | | | | ✓ |

Notes:

- `admin` inherits all capabilities in Keycloak dev users and in API checks via `hasAnyRole(..., 'admin')`.
- `publisher` alone can publish but cannot create drafts unless they also hold another role (see dev users below).
- FAQ **delete** is admin-only; create/update remain with `comms_editor`.

### Dev users (local Docker only)

| Email | Roles |
|-------|-------|
| `pm@fpr.demo` | program_manager, publisher |
| `editor@fpr.demo` | comms_editor, publisher |
| `admin@fpr.demo` | admin (+ all roles) |

Password for all: `demo`

### Implementation

- `JwtRoleConverter` maps Keycloak `realm_access.roles` → `ROLE_*` authorities.
- `@EnableMethodSecurity` on `SecurityConfig`.
- `@PreAuthorize` on admin controllers; publish endpoints additionally require `publisher`.
- `AccessDeniedException` → HTTP 403 Problem Detail (`Access denied`).
- Integration tests in `RbacIntegrationTest` assert 403/200 per role.

## Consequences

- Unauthorized actions return **403** with a consistent JSON error body.
- Admin UI should hide nav/actions the current user cannot perform (defense in depth; API remains authoritative).
- New admin endpoints must declare roles explicitly; default authenticated-only is insufficient.

## References

- Keycloak realm: `infra/keycloak/fpr-realm.json`
- Tests: `api/src/test/java/org/firstprfoundation/RbacIntegrationTest.java`
