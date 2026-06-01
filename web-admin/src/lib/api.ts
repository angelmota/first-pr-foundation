import type {
  AnnouncementDetail,
  AuditPage,
  Banner,
  CreateAnnouncementInput,
  CreateBannerInput,
  CreateFaqInput,
  CreateProgramInput,
  Faq,
  PresignUploadResponse,
  ProgramDetail,
  UpdateAnnouncementInput,
  UpdateBannerInput,
  UpdateFaqInput,
  UpdateProgramInput,
} from "./types";
import type Keycloak from "keycloak-js";

const apiBase = () =>
  process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

async function parseError(response: Response): Promise<string> {
  try {
    const body = (await response.json()) as { detail?: string };
    return body.detail ?? response.statusText;
  } catch {
    return response.statusText;
  }
}

async function authHeaders(keycloak: Keycloak): Promise<HeadersInit> {
  await keycloak.updateToken(30);
  const token = keycloak.token;
  if (!token) {
    throw new Error("Not authenticated");
  }
  return { Authorization: `Bearer ${token}` };
}

async function jsonRequest<T>(
  keycloak: Keycloak,
  path: string,
  init?: RequestInit,
): Promise<T> {
  const response = await fetch(`${apiBase()}${path}`, {
    ...init,
    headers: {
      ...(await authHeaders(keycloak)),
      ...(init?.headers ?? {}),
    },
    cache: "no-store",
  });
  if (!response.ok) {
    throw new Error(await parseError(response));
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json();
}

export async function listPrograms(keycloak: Keycloak): Promise<ProgramDetail[]> {
  return jsonRequest(keycloak, "/api/v1/admin/programs");
}

export async function createProgram(
  keycloak: Keycloak,
  input: CreateProgramInput,
): Promise<ProgramDetail> {
  return jsonRequest(keycloak, "/api/v1/admin/programs", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function updateProgram(
  keycloak: Keycloak,
  id: string,
  input: UpdateProgramInput,
): Promise<ProgramDetail> {
  return jsonRequest(keycloak, `/api/v1/admin/programs/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function publishProgram(
  keycloak: Keycloak,
  id: string,
): Promise<ProgramDetail> {
  return jsonRequest(keycloak, `/api/v1/admin/programs/${id}/publish`, {
    method: "POST",
  });
}

export async function presignUpload(
  keycloak: Keycloak,
  filename: string,
  contentType: string,
): Promise<PresignUploadResponse> {
  return jsonRequest(keycloak, "/api/v1/admin/assets/presign-upload", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ filename, contentType }),
  });
}

export async function attachProgramHero(
  keycloak: Keycloak,
  id: string,
  assetKey: string,
): Promise<ProgramDetail> {
  return jsonRequest(keycloak, `/api/v1/admin/programs/${id}/hero`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ assetKey }),
  });
}

export async function listAnnouncements(
  keycloak: Keycloak,
): Promise<AnnouncementDetail[]> {
  return jsonRequest(keycloak, "/api/v1/admin/announcements");
}

export async function createAnnouncement(
  keycloak: Keycloak,
  input: CreateAnnouncementInput,
): Promise<AnnouncementDetail> {
  return jsonRequest(keycloak, "/api/v1/admin/announcements", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function updateAnnouncement(
  keycloak: Keycloak,
  id: string,
  input: UpdateAnnouncementInput,
): Promise<AnnouncementDetail> {
  return jsonRequest(keycloak, `/api/v1/admin/announcements/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function publishAnnouncement(
  keycloak: Keycloak,
  id: string,
): Promise<AnnouncementDetail> {
  return jsonRequest(keycloak, `/api/v1/admin/announcements/${id}/publish`, {
    method: "POST",
  });
}

export async function listFaqs(keycloak: Keycloak): Promise<Faq[]> {
  return jsonRequest(keycloak, "/api/v1/admin/faqs");
}

export async function createFaq(
  keycloak: Keycloak,
  input: CreateFaqInput,
): Promise<Faq> {
  return jsonRequest(keycloak, "/api/v1/admin/faqs", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function updateFaq(
  keycloak: Keycloak,
  id: string,
  input: UpdateFaqInput,
): Promise<Faq> {
  return jsonRequest(keycloak, `/api/v1/admin/faqs/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function deleteFaq(keycloak: Keycloak, id: string): Promise<void> {
  await jsonRequest<void>(keycloak, `/api/v1/admin/faqs/${id}`, {
    method: "DELETE",
  });
}

export async function listBanners(keycloak: Keycloak): Promise<Banner[]> {
  return jsonRequest(keycloak, "/api/v1/admin/banners");
}

export async function createBanner(
  keycloak: Keycloak,
  input: CreateBannerInput,
): Promise<Banner> {
  return jsonRequest(keycloak, "/api/v1/admin/banners", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function updateBanner(
  keycloak: Keycloak,
  id: string,
  input: UpdateBannerInput,
): Promise<Banner> {
  return jsonRequest(keycloak, `/api/v1/admin/banners/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function listAuditEvents(
  keycloak: Keycloak,
  page = 0,
): Promise<AuditPage> {
  return jsonRequest(keycloak, `/api/v1/admin/audit-events?page=${page}&size=20`);
}
