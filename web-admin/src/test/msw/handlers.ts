import { http, HttpResponse } from "msw";
import {
  announcementDetail,
  auditEvent,
  bannerEntry,
  draftProgram,
  faqEntry,
  programDetail,
} from "./fixtures";

export const API_BASE = "http://localhost:8080";

export const adminHandlers = [
  http.get(`${API_BASE}/api/v1/admin/programs`, () => {
    return HttpResponse.json([programDetail, draftProgram]);
  }),
  http.post(`${API_BASE}/api/v1/admin/programs`, async ({ request }) => {
    const body = (await request.json()) as Record<string, string>;
    return HttpResponse.json({
      ...draftProgram,
      slug: body.slug,
      title: body.title,
      summary: body.summary,
      bodyMd: body.bodyMd,
    });
  }),
  http.put(`${API_BASE}/api/v1/admin/programs/:id`, async ({ request }) => {
    const body = (await request.json()) as Record<string, string>;
    return HttpResponse.json({
      ...programDetail,
      title: body.title,
      summary: body.summary,
      bodyMd: body.bodyMd,
    });
  }),
  http.get(`${API_BASE}/api/v1/admin/announcements`, () => {
    return HttpResponse.json([announcementDetail]);
  }),
  http.post(`${API_BASE}/api/v1/admin/announcements`, async ({ request }) => {
    const body = (await request.json()) as Record<string, unknown>;
    return HttpResponse.json({
      ...announcementDetail,
      id: "b2000000-0000-4000-8000-000000000002",
      title: body.title,
      bodyMd: body.bodyMd,
      pinned: body.pinned,
      status: "DRAFT",
    });
  }),
  http.get(`${API_BASE}/api/v1/admin/faqs`, () => HttpResponse.json([faqEntry])),
  http.post(`${API_BASE}/api/v1/admin/faqs`, async ({ request }) => {
    const body = (await request.json()) as Record<string, unknown>;
    return HttpResponse.json({
      id: "c3000000-0000-4000-8000-000000000002",
      question: body.question,
      answerMd: body.answerMd,
      category: body.category,
      sortOrder: body.sortOrder,
      updatedAt: new Date().toISOString(),
    });
  }),
  http.delete(`${API_BASE}/api/v1/admin/faqs/:id`, () => new HttpResponse(null, { status: 204 })),
  http.get(`${API_BASE}/api/v1/admin/banners`, () => HttpResponse.json([bannerEntry])),
  http.post(`${API_BASE}/api/v1/admin/banners`, async ({ request }) => {
    const body = (await request.json()) as Record<string, unknown>;
    return HttpResponse.json({
      id: "d4000000-0000-4000-8000-000000000002",
      message: body.message,
      active: body.active,
      startsAt: body.startsAt,
      endsAt: body.endsAt,
      updatedAt: new Date().toISOString(),
    });
  }),
  http.get(`${API_BASE}/api/v1/admin/audit-events`, ({ request }) => {
    const page = Number(new URL(request.url).searchParams.get("page") ?? "0");
    if (page === 0) {
      return HttpResponse.json({
        content: [auditEvent],
        totalElements: 21,
        totalPages: 2,
        number: 0,
      });
    }
    return HttpResponse.json({
      content: [{ ...auditEvent, id: "e5000000-0000-4000-8000-000000000002", action: "FAQ_CREATED" }],
      totalElements: 21,
      totalPages: 2,
      number: page,
    });
  }),
];

export const handlers = [...adminHandlers];

export function emptyProgramsHandler() {
  return http.get(`${API_BASE}/api/v1/admin/programs`, () => HttpResponse.json([]));
}

export function programsErrorHandler(detail = "Forbidden") {
  return http.get(`${API_BASE}/api/v1/admin/programs`, () =>
    HttpResponse.json({ detail }, { status: 403 }),
  );
}

export function emptyAnnouncementsHandler() {
  return http.get(`${API_BASE}/api/v1/admin/announcements`, () => HttpResponse.json([]));
}

export function emptyFaqsHandler() {
  return http.get(`${API_BASE}/api/v1/admin/faqs`, () => HttpResponse.json([]));
}
