# SQL test slices

Flyway migrations (`src/main/resources/db/migration`) load the shared H2 seed on every `@SpringBootTest` with profile `test`.

## Stable seed IDs

Use `org.firstprfoundation.support.TestSeedIds` for the IDs referenced most often in tests. The full catalog from migrations V3–V7:

| Constant | UUID | Migration | Table | Slug / key field |
|----------|------|-----------|-------|------------------|
| `COMMUNITY_GRANTS_PROGRAM` | `a1000000-0000-4000-8000-000000000001` | V3 | programs | `community-grants` (PUBLISHED) |
| `PARTNERSHIP_NETWORK_PROGRAM` | `a1000000-0000-4000-8000-000000000002` | V3 | programs | `partnership-network` (PUBLISHED) |
| `YOUTH_LEADERSHIP_PROGRAM` | `a1000000-0000-4000-8000-000000000003` | V3 | programs | `youth-leadership` (DRAFT) |
| `CIVIC_EDUCATION_PROGRAM` | `a1000000-0000-4000-8000-000000000004` | V7 | programs | `civic-education` (PUBLISHED) |
| `RURAL_HEALTH_GRANTS_PROGRAM` | `a1000000-0000-4000-8000-000000000005` | V7 | programs | `rural-health-grants` (PUBLISHED) |
| `SPRING_GRANT_ANNOUNCEMENT` | `b2000000-0000-4000-8000-000000000001` | V6 | announcements | pinned, PUBLISHED |
| `DRAFT_SUMMER_ANNOUNCEMENT` | `b2000000-0000-4000-8000-000000000004` | V7 | announcements | DRAFT |
| `GENERAL_FAQ` | `c3000000-0000-4000-8000-000000000001` | V6 | faqs | Grants / sortOrder 1 |
| `ACTIVE_BANNER` | `d4000000-0000-4000-8000-000000000001` | V6 | banners | active through 2026 |

Additional seeded rows without dedicated constants:

| UUID | Migration | Table | Notes |
|------|-----------|-------|-------|
| `b2000000-0000-4000-8000-000000000002` | V6 | announcements | Partnership Summit Recap |
| `b2000000-0000-4000-8000-000000000003` | V7 | announcements | Civic Education Fellowship announcement |
| `c3000000-0000-4000-8000-000000000002`–`000005` | V6/V7 | faqs | remaining FAQ seed rows |
| `d4000000-0000-4000-8000-000000000002` | V7 | banners | inactive civic-education banner |

Expected row counts after all migrations: **5** programs, **4** announcements, **5** FAQs, **2** banners.

## Isolated scenarios

- Prefer stable IDs from `TestSeedIds`.
- Add `@Sql(scripts = "/sql/your-scenario.sql", executionPhase = AFTER_TEST_METHOD)` only when a test must mutate seed data and leave no side effects for the next test; pair with `@Transactional` where appropriate.

Example cleanup after inserting a throwaway row:

```java
@Sql(
    scripts = "/sql/delete-throwaway-program.sql",
    executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
```

## Persistence tests

- `FlywayMigrationTest` — applies all migrations to an empty in-memory database.
- `SeedDataIntegrationTest` — asserts `TestSeedIds` resolve to expected seed rows.
- `ProgramSlugConstraintIntegrationTest` — duplicate program slug returns HTTP 409.
