INSERT INTO announcements (id, title, body_md, status, pinned, published_at, created_at, updated_at)
VALUES
    (
        'b2000000-0000-4000-8000-000000000001',
        'Spring Grant Cycle Opens March 1',
        '## Apply now

Community organizations can submit proposals for the **Spring 2026 grant cycle** starting March 1.

Information sessions run every Tuesday in February.',
        'PUBLISHED',
        TRUE,
        TIMESTAMP WITH TIME ZONE '2026-02-10 09:00:00+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'b2000000-0000-4000-8000-000000000002',
        'Partnership Summit Recap',
        '## Highlights

Over 40 organizations joined our annual partnership summit to share best practices and plan collaborative projects.',
        'PUBLISHED',
        FALSE,
        TIMESTAMP WITH TIME ZONE '2026-01-20 16:00:00+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );

INSERT INTO faqs (id, question, answer_md, category, sort_order, created_at, updated_at)
VALUES
    (
        'c3000000-0000-4000-8000-000000000001',
        'Who can apply for a community grant?',
        'Eligible applicants include registered 501(c)(3) organizations and fiscally sponsored projects serving local communities.',
        'Grants',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'c3000000-0000-4000-8000-000000000002',
        'When are funding decisions announced?',
        'Grant decisions are announced within **30 days** of each quarterly review deadline.',
        'Grants',
        2,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'c3000000-0000-4000-8000-000000000003',
        'How do I partner with First PR Foundation?',
        'Contact our partnerships team through the admin portal or email partnerships@fpr.demo (fictional).',
        'Partnerships',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );

INSERT INTO banners (id, message, active, starts_at, ends_at, created_at, updated_at)
VALUES
    (
        'd4000000-0000-4000-8000-000000000001',
        'Spring grant applications open March 1 — visit Programs to learn more.',
        TRUE,
        TIMESTAMP WITH TIME ZONE '2026-01-01 00:00:00+00',
        TIMESTAMP WITH TIME ZONE '2026-12-31 23:59:59+00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );
