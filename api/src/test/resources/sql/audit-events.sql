INSERT INTO audit_events (id, event_id, actor_sub, action, entity_type, entity_id, occurred_at, created_at)
VALUES
    (
        'e5000000-0000-4000-8000-000000000001',
        'e6000000-0000-4000-8000-000000000001',
        'editor@fpr.demo',
        'PROGRAM_PUBLISHED',
        'program',
        'a1000000-0000-4000-8000-000000000001',
        TIMESTAMP WITH TIME ZONE '2026-03-15 10:00:00+00',
        TIMESTAMP WITH TIME ZONE '2026-03-15 10:00:01+00'
    ),
    (
        'e5000000-0000-4000-8000-000000000002',
        'e6000000-0000-4000-8000-000000000002',
        'pm@fpr.demo',
        'PROGRAM_CREATED',
        'program',
        'a1000000-0000-4000-8000-000000000002',
        TIMESTAMP WITH TIME ZONE '2026-02-01 09:00:00+00',
        TIMESTAMP WITH TIME ZONE '2026-02-01 09:00:01+00'
    );
