import type {
  AnnouncementDetail,
  AuditEvent,
  Banner,
  Faq,
  ProgramDetail,
} from "@/lib/types";

export const programDetail: ProgramDetail = {
  id: "a1000000-0000-4000-8000-000000000001",
  slug: "community-grants",
  title: "Community Grants Program",
  summary: "Funding for neighborhood-led projects.",
  bodyMd: "## Overview\n\nGrant details.",
  status: "PUBLISHED",
  heroAssetKey: null,
  publishedAt: "2026-01-15T10:00:00Z",
  createdAt: "2026-01-01T00:00:00Z",
  updatedAt: "2026-01-01T00:00:00Z",
};

export const draftProgram: ProgramDetail = {
  ...programDetail,
  id: "a1000000-0000-4000-8000-000000000002",
  slug: "youth-leadership",
  title: "Youth Leadership Fellowship",
  status: "DRAFT",
  publishedAt: null,
};

export const announcementDetail: AnnouncementDetail = {
  id: "b2000000-0000-4000-8000-000000000001",
  title: "Spring Grant Cycle Opens March 1",
  bodyMd: "Applications open soon.",
  status: "PUBLISHED",
  pinned: true,
  publishedAt: "2026-02-10T10:00:00Z",
  createdAt: "2026-01-01T00:00:00Z",
  updatedAt: "2026-01-01T00:00:00Z",
};

export const faqEntry: Faq = {
  id: "c3000000-0000-4000-8000-000000000001",
  question: "Who can apply for a community grant?",
  answerMd: "Registered 501(c)(3) organizations.",
  category: "Grants",
  sortOrder: 1,
  updatedAt: "2026-01-01T00:00:00Z",
};

export const bannerEntry: Banner = {
  id: "d4000000-0000-4000-8000-000000000001",
  message: "Grant applications close April 30.",
  active: true,
  startsAt: "2026-03-01T00:00:00Z",
  endsAt: "2026-04-30T23:59:59Z",
  updatedAt: "2026-03-01T00:00:00Z",
};

export const auditEvent: AuditEvent = {
  id: "e5000000-0000-4000-8000-000000000001",
  eventId: "e5000000-0000-4000-8000-000000000099",
  actorSub: "admin@fpr.demo",
  action: "PROGRAM_PUBLISHED",
  entityType: "program",
  entityId: programDetail.id,
  occurredAt: "2026-02-10T10:00:00Z",
};
