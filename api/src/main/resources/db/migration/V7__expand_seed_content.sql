INSERT INTO programs (id, slug, title, summary, body_md, status, published_at, created_at, updated_at)
VALUES
    (
        'a1000000-0000-4000-8000-000000000004',
        'civic-education',
        'Civic Education Fellowship',
        'Year-long curriculum and mentorship for educators building civics programs in underserved schools.',
        '## Program goals

Fellows receive **$12,000 stipends**, classroom materials, and quarterly coaching from experienced civic educators.

## Who should apply

Public school teachers and nonprofit educators with at least two years of classroom experience.',
        'PUBLISHED',
        TIMESTAMP WITH TIME ZONE '2026-02-15 11:00:00+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'a1000000-0000-4000-8000-000000000005',
        'rural-health-grants',
        'Rural Health Access Grants',
        'Micro-grants for mobile clinics and telehealth pilots in rural counties.',
        '## Overview

Awards range from **$2,500 to $15,000** for equipment, staffing, and community outreach.

Applications reviewed on a rolling basis through December 2026.',
        'PUBLISHED',
        TIMESTAMP WITH TIME ZONE '2026-03-01 09:00:00+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );

INSERT INTO announcements (id, title, body_md, status, pinned, published_at, created_at, updated_at)
VALUES
    (
        'b2000000-0000-4000-8000-000000000003',
        'Civic Education Fellowship — Applications Open',
        '## Now accepting applications

Educators nationwide can apply for the **2026–27 fellowship cohort**. Info sessions run every Thursday in June.',
        'PUBLISHED',
        FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-10 10:00:00+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'b2000000-0000-4000-8000-000000000004',
        'Draft: Summer Newsletter',
        'This announcement is still in draft and should not appear on the public site.',
        'DRAFT',
        FALSE,
        NULL,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );

INSERT INTO faqs (id, question, answer_md, category, sort_order, created_at, updated_at)
VALUES
    (
        'c3000000-0000-4000-8000-000000000004',
        'What is the typical grant timeline?',
        'From application to first disbursement usually takes **6–8 weeks** after the review committee meets.',
        'Grants',
        3,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'c3000000-0000-4000-8000-000000000005',
        'Can students apply for the Youth Leadership Initiative?',
        'The initiative is in development. Subscribe to announcements for the official launch date.',
        'Programs',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );

INSERT INTO banners (id, message, active, starts_at, ends_at, created_at, updated_at)
VALUES
    (
        'd4000000-0000-4000-8000-000000000002',
        'Civic Education Fellowship applications are open — see Programs for details.',
        FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-01 00:00:00+00',
        TIMESTAMP WITH TIME ZONE '2026-06-30 23:59:59+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );
