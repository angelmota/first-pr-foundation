import type {
  AnnouncementSummary,
  Banner,
  Faq,
  ProgramDetail,
  ProgramSummary,
} from "./types";

function apiBase(): string {
  if (typeof window === "undefined" && process.env.API_INTERNAL_URL) {
    return process.env.API_INTERNAL_URL;
  }
  return process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
}

export function heroImageUrl(assetKey: string | null): string | null {
  if (!assetKey) {
    return null;
  }
  const base =
    process.env.NEXT_PUBLIC_MINIO_PUBLIC_BASE_URL ??
    "http://localhost:9000/fpr-assets";
  return `${base}/${assetKey}`;
}

export async function fetchPublishedPrograms(): Promise<ProgramSummary[]> {
  const response = await fetch(`${apiBase()}/api/v1/public/programs`, {
    cache: "no-store",
  });
  if (!response.ok) {
    throw new Error("Failed to load programs");
  }
  return response.json();
}

export async function fetchPublishedProgram(
  slug: string,
): Promise<ProgramDetail | null> {
  const response = await fetch(`${apiBase()}/api/v1/public/programs/${slug}`, {
    cache: "no-store",
  });
  if (response.status === 404) {
    return null;
  }
  if (!response.ok) {
    throw new Error("Failed to load program");
  }
  return response.json();
}

export async function fetchPublishedAnnouncements(): Promise<
  AnnouncementSummary[]
> {
  const response = await fetch(`${apiBase()}/api/v1/public/announcements`, {
    cache: "no-store",
  });
  if (!response.ok) {
    throw new Error("Failed to load announcements");
  }
  return response.json();
}

export async function fetchFaqs(): Promise<Faq[]> {
  const response = await fetch(`${apiBase()}/api/v1/public/faqs`, {
    cache: "no-store",
  });
  if (!response.ok) {
    throw new Error("Failed to load FAQs");
  }
  return response.json();
}

export async function fetchActiveBanner(): Promise<Banner | null> {
  const response = await fetch(`${apiBase()}/api/v1/public/banners/active`, {
    cache: "no-store",
  });
  if (response.status === 404) {
    return null;
  }
  if (!response.ok) {
    return null;
  }
  return response.json();
}
