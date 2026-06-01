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

export interface CreateProgramInput {
  slug: string;
  title: string;
  summary: string;
  bodyMd: string;
}

export interface UpdateProgramInput {
  title: string;
  summary: string;
  bodyMd: string;
}

export interface AnnouncementDetail {
  id: string;
  title: string;
  bodyMd: string;
  status: ProgramStatus;
  pinned: boolean;
  publishedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateAnnouncementInput {
  title: string;
  bodyMd: string;
  pinned: boolean;
}

export interface UpdateAnnouncementInput {
  title: string;
  bodyMd: string;
  pinned: boolean;
}

export interface Faq {
  id: string;
  question: string;
  answerMd: string;
  category: string;
  sortOrder: number;
  updatedAt: string;
}

export interface CreateFaqInput {
  question: string;
  answerMd: string;
  category: string;
  sortOrder: number;
}

export type UpdateFaqInput = CreateFaqInput;

export interface Banner {
  id: string;
  message: string;
  active: boolean;
  startsAt: string;
  endsAt: string;
  updatedAt: string;
}

export interface CreateBannerInput {
  message: string;
  active: boolean;
  startsAt: string;
  endsAt: string;
}

export type UpdateBannerInput = CreateBannerInput;

export interface PresignUploadResponse {
  assetKey: string;
  uploadUrl: string;
  publicUrl: string;
}

export interface AuditEvent {
  id: string;
  eventId: string;
  actorSub: string;
  action: string;
  entityType: string;
  entityId: string;
  occurredAt: string;
}

export interface AuditPage {
  content: AuditEvent[];
  totalElements: number;
  totalPages: number;
  number: number;
}
