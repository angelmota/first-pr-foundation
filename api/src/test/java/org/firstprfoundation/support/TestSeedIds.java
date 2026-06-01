package org.firstprfoundation.support;

import java.util.UUID;

/**
 * Stable UUIDs from Flyway seed migrations (V3–V7).
 * Use with {@code @Sql} slices when tests need predictable entities.
 *
 * @see src/test/resources/sql/README.md for the full seed catalog
 */
public final class TestSeedIds {

    private TestSeedIds() {
    }

    public static final UUID COMMUNITY_GRANTS_PROGRAM =
            UUID.fromString("a1000000-0000-4000-8000-000000000001");
    public static final UUID PARTNERSHIP_NETWORK_PROGRAM =
            UUID.fromString("a1000000-0000-4000-8000-000000000002");
    public static final UUID YOUTH_LEADERSHIP_PROGRAM =
            UUID.fromString("a1000000-0000-4000-8000-000000000003");
    public static final UUID CIVIC_EDUCATION_PROGRAM =
            UUID.fromString("a1000000-0000-4000-8000-000000000004");
    public static final UUID RURAL_HEALTH_GRANTS_PROGRAM =
            UUID.fromString("a1000000-0000-4000-8000-000000000005");

    public static final UUID SPRING_GRANT_ANNOUNCEMENT =
            UUID.fromString("b2000000-0000-4000-8000-000000000001");
    public static final UUID DRAFT_SUMMER_ANNOUNCEMENT =
            UUID.fromString("b2000000-0000-4000-8000-000000000004");

    public static final UUID GENERAL_FAQ =
            UUID.fromString("c3000000-0000-4000-8000-000000000001");

    public static final UUID ACTIVE_BANNER =
            UUID.fromString("d4000000-0000-4000-8000-000000000001");
}
