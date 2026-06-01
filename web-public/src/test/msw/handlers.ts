import { http, HttpResponse } from "msw";
import {
  activeBanner,
  announcementSummary,
  faqEntry,
  programDetail,
  programSummary,
} from "./fixtures";

export const API_BASE = "http://localhost:8080";

export const publicHandlers = [
  http.get(`${API_BASE}/api/v1/public/programs`, () => {
    return HttpResponse.json([programSummary]);
  }),
  http.get(`${API_BASE}/api/v1/public/programs/:slug`, ({ params }) => {
    if (params.slug === programDetail.slug) {
      return HttpResponse.json(programDetail);
    }
    return new HttpResponse(null, { status: 404 });
  }),
  http.get(`${API_BASE}/api/v1/public/announcements`, () => {
    return HttpResponse.json([announcementSummary]);
  }),
  http.get(`${API_BASE}/api/v1/public/faqs`, () => {
    return HttpResponse.json([faqEntry]);
  }),
  http.get(`${API_BASE}/api/v1/public/banners/active`, () => {
    return HttpResponse.json(null);
  }),
];

export const handlers = [...publicHandlers];

export function emptyProgramsHandler() {
  return http.get(`${API_BASE}/api/v1/public/programs`, () => HttpResponse.json([]));
}

export function activeBannerHandler() {
  return http.get(`${API_BASE}/api/v1/public/banners/active`, () =>
    HttpResponse.json(activeBanner),
  );
}

export function bannerErrorHandler() {
  return http.get(`${API_BASE}/api/v1/public/banners/active`, () =>
    new HttpResponse(null, { status: 500 }),
  );
}

export function programsErrorHandler() {
  return http.get(`${API_BASE}/api/v1/public/programs`, () =>
    new HttpResponse(null, { status: 500 }),
  );
}
