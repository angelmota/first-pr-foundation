export type ProgramStatus = "DRAFT" | "PUBLISHED" | "ARCHIVED";

export interface ProgramSummary {
  id: string;
  slug: string;
  title: string;
  summary: string;
  status: ProgramStatus;
  publishedAt: string | null;
}

export interface ProgramDetail extends ProgramSummary {
  bodyMd: string;
  heroAssetKey: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface AnnouncementSummary {
  id: string;
  title: string;
  status: ProgramStatus;
  pinned: boolean;
  publishedAt: string | null;
}

export interface Faq {
  id: string;
  question: string;
  answerMd: string;
  category: string;
  sortOrder: number;
  updatedAt: string;
}

export interface Banner {
  id: string;
  message: string;
  active: boolean;
  startsAt: string;
  endsAt: string;
  updatedAt: string;
}
