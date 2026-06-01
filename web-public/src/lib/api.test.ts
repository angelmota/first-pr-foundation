import { describe, it, expect } from "vitest";
import {
  fetchActiveBanner,
  fetchFaqs,
  fetchPublishedAnnouncements,
  fetchPublishedProgram,
  fetchPublishedPrograms,
  heroImageUrl,
} from "@/lib/api";
import { server } from "@/test/msw/server";
import { http, HttpResponse } from "msw";
import { API_BASE, programsErrorHandler } from "@/test/msw/handlers";
import { programDetail } from "@/test/msw/fixtures";

describe("api", () => {
  describe("heroImageUrl", () => {
    it("returnsNull_whenAssetKeyMissing", () => {
      expect(heroImageUrl(null)).toBeNull();
    });

    it("buildsMinioUrl_fromAssetKey", () => {
      expect(heroImageUrl("programs/hero.jpg")).toBe(
        "http://localhost:9000/fpr-assets/programs/hero.jpg",
      );
    });
  });

  describe("fetchPublishedPrograms", () => {
    it("returnsPrograms_whenApiSucceeds", async () => {
      const programs = await fetchPublishedPrograms();
      expect(programs).toHaveLength(1);
      expect(programs[0]?.slug).toBe("community-grants");
    });

    it("throws_whenApiReturnsError", async () => {
      server.use(programsErrorHandler());
      await expect(fetchPublishedPrograms()).rejects.toThrow("Failed to load programs");
    });
  });

  describe("fetchPublishedProgram", () => {
    it("returnsDetail_forKnownSlug", async () => {
      const program = await fetchPublishedProgram(programDetail.slug);
      expect(program?.title).toBe(programDetail.title);
    });

    it("returnsNull_forUnknownSlug", async () => {
      const program = await fetchPublishedProgram("missing-program");
      expect(program).toBeNull();
    });

    it("throws_whenApiReturnsServerError", async () => {
      server.use(
        http.get(`${API_BASE}/api/v1/public/programs/:slug`, () =>
          new HttpResponse(null, { status: 500 }),
        ),
      );
      await expect(fetchPublishedProgram(programDetail.slug)).rejects.toThrow(
        "Failed to load program",
      );
    });
  });

  describe("fetchPublishedAnnouncements", () => {
    it("returnsAnnouncements_whenApiSucceeds", async () => {
      const announcements = await fetchPublishedAnnouncements();
      expect(announcements[0]?.title).toContain("Spring Grant Cycle");
    });
  });

  describe("fetchFaqs", () => {
    it("returnsFaqs_whenApiSucceeds", async () => {
      const faqs = await fetchFaqs();
      expect(faqs[0]?.category).toBe("Grants");
    });
  });

  describe("fetchActiveBanner", () => {
    it("returnsNull_whenNoActiveBanner", async () => {
      expect(await fetchActiveBanner()).toBeNull();
    });

    it("returnsNull_whenApiReturns404", async () => {
      server.use(
        http.get(`${API_BASE}/api/v1/public/banners/active`, () =>
          new HttpResponse(null, { status: 404 }),
        ),
      );
      expect(await fetchActiveBanner()).toBeNull();
    });

    it("returnsNull_whenApiReturnsServerError", async () => {
      server.use(
        http.get(`${API_BASE}/api/v1/public/banners/active`, () =>
          new HttpResponse(null, { status: 500 }),
        ),
      );
      expect(await fetchActiveBanner()).toBeNull();
    });
  });
});
