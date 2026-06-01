import type {
  AnnouncementSummary,
  Faq,
  ProgramDetail,
  ProgramSummary,
} from "@/lib/types";

export const programSummary: ProgramSummary = {
  id: "a1000000-0000-4000-8000-000000000001",
  slug: "community-grants",
  title: "Community Grants Program",
  summary: "Funding for neighborhood-led projects.",
  status: "PUBLISHED",
  publishedAt: "2026-01-15T10:00:00Z",
};

export const programDetail: ProgramDetail = {
  ...programSummary,
  bodyMd: "## Overview\n\nApply for **community grants**.\n\n- Local nonprofits\n- Schools",
  heroAssetKey: "programs/community-grants/hero.jpg",
  createdAt: "2026-01-01T00:00:00Z",
  updatedAt: "2026-01-15T10:00:00Z",
};

export const announcementSummary: AnnouncementSummary = {
  id: "b2000000-0000-4000-8000-000000000001",
  title: "Spring Grant Cycle Opens March 1",
  status: "PUBLISHED",
  pinned: true,
  publishedAt: "2026-02-10T10:00:00Z",
};

export const faqEntry: Faq = {
  id: "c3000000-0000-4000-8000-000000000001",
  question: "Who can apply for a community grant?",
  answerMd: "Registered 501(c)(3) organizations.",
  category: "Grants",
  sortOrder: 1,
  updatedAt: "2026-01-01T00:00:00Z",
};

export const activeBanner = {
  id: "d4000000-0000-4000-8000-000000000001",
  message: "Grant applications close April 30.",
  active: true,
  startsAt: "2026-03-01T00:00:00Z",
  endsAt: "2026-04-30T23:59:59Z",
  updatedAt: "2026-03-01T00:00:00Z",
};
