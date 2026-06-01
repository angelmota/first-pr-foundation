INSERT INTO programs (id, slug, title, summary, body_md, status, published_at, created_at, updated_at)
VALUES
    (
        'a1000000-0000-4000-8000-000000000001',
        'community-grants',
        'Community Grants Program',
        'Funding for neighborhood-led projects in education, health, and civic engagement.',
        '## Overview

The Community Grants Program supports local organizations with awards from **$5,000 to $50,000**.

Applications are reviewed quarterly by our program committee.',
        'PUBLISHED',
        TIMESTAMP WITH TIME ZONE '2026-01-15 10:00:00+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'a1000000-0000-4000-8000-000000000002',
        'partnership-network',
        'Partnership Network',
        'Connecting nonprofits with corporate and municipal partners for shared impact.',
        '## About

The Partnership Network matches mission-aligned organizations for collaborative programming and resource sharing.',
        'PUBLISHED',
        TIMESTAMP WITH TIME ZONE '2026-02-01 14:30:00+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'a1000000-0000-4000-8000-000000000003',
        'youth-leadership',
        'Youth Leadership Initiative',
        'Draft fellowship for high-school students exploring public service careers.',
        '## Draft

This program page is not yet published.',
        'DRAFT',
        NULL,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );
