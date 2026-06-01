import { describe, it, expect } from "vitest";
import {
  SLUG_PATTERN,
  hasFieldErrors,
  validateAnnouncement,
  validateBanner,
  validateFaq,
  validateProgramCreate,
  validateProgramUpdate,
} from "@/lib/validation";

/** Mirrors org.firstprfoundation.web.dto.ValidationLimits (API DTO limits). */
const API_LIMITS = {
  TITLE_MAX: 255,
  SLUG_MAX: 120,
  SUMMARY_MAX: 500,
  BODY_MD_MAX: 50_000,
  FAQ_QUESTION_MAX: 500,
  FAQ_CATEGORY_MAX: 64,
  BANNER_MESSAGE_MAX: 500,
  SORT_ORDER_MAX: 9_999,
} as const;

describe("validation", () => {
  it("hasFieldErrors_returnsTrueWhenErrorsPresent", () => {
    expect(hasFieldErrors({ slug: "Required" })).toBe(true);
    expect(hasFieldErrors({})).toBe(false);
  });

  describe("validateProgramCreate", () => {
    it("acceptsValidKebabSlug", () => {
      const errors = validateProgramCreate({
        slug: "youth-leadership",
        title: "Youth Leadership",
        summary: "Summary",
        bodyMd: "Body",
      });
      expect(errors).toEqual({});
    });

    it("rejectsInvalidSlugPattern", () => {
      const errors = validateProgramCreate({
        slug: "Invalid_Slug",
        title: "Title",
        summary: "Summary",
        bodyMd: "Body",
      });
      expect(errors.slug).toContain("kebab-case");
    });

    it("rejectsMissingRequiredFields", () => {
      const errors = validateProgramCreate({ slug: "", title: "", summary: "", bodyMd: "" });
      expect(errors.slug).toBeDefined();
      expect(errors.title).toBeDefined();
      expect(errors.summary).toBeDefined();
      expect(errors.bodyMd).toBeDefined();
    });

    it("slugMaxLength_matchesApiDto", () => {
      const slug = "a".repeat(API_LIMITS.SLUG_MAX + 1);
      const errors = validateProgramCreate({
        slug,
        title: "Title",
        summary: "Summary",
        bodyMd: "Body",
      });
      expect(errors.slug).toContain(String(API_LIMITS.SLUG_MAX));
    });

    it("titleMaxLength_matchesApiDto", () => {
      const errors = validateProgramCreate({
        slug: "valid-slug",
        title: "t".repeat(API_LIMITS.TITLE_MAX + 1),
        summary: "Summary",
        bodyMd: "Body",
      });
      expect(errors.title).toContain(String(API_LIMITS.TITLE_MAX));
    });
  });

  describe("validateProgramUpdate", () => {
    it("summaryMaxLength_matchesApiDto", () => {
      const errors = validateProgramUpdate({
        title: "Title",
        summary: "s".repeat(API_LIMITS.SUMMARY_MAX + 1),
        bodyMd: "Body",
      });
      expect(errors.summary).toContain(String(API_LIMITS.SUMMARY_MAX));
    });
  });

  describe("validateAnnouncement", () => {
    it("bodyMaxLength_matchesApiDto", () => {
      const errors = validateAnnouncement({
        title: "Title",
        bodyMd: "b".repeat(API_LIMITS.BODY_MD_MAX + 1),
      });
      expect(errors.bodyMd).toContain(String(API_LIMITS.BODY_MD_MAX));
    });
  });

  describe("validateFaq", () => {
    it("categoryMaxLength_matchesApiDto", () => {
      const errors = validateFaq({
        question: "Question?",
        answerMd: "Answer",
        category: "c".repeat(API_LIMITS.FAQ_CATEGORY_MAX + 1),
        sortOrder: 1,
      });
      expect(errors.category).toContain(String(API_LIMITS.FAQ_CATEGORY_MAX));
    });

    it("rejectsSortOrderAboveApiMax", () => {
      const errors = validateFaq({
        question: "Question?",
        answerMd: "Answer",
        category: "General",
        sortOrder: API_LIMITS.SORT_ORDER_MAX + 1,
      });
      expect(errors.sortOrder).toContain(String(API_LIMITS.SORT_ORDER_MAX));
    });
  });

  describe("validateBanner", () => {
    it("requiresEndOnOrAfterStart", () => {
      const errors = validateBanner({
        message: "Alert",
        startsAt: "2026-06-01T12:00",
        endsAt: "2026-05-01T12:00",
      });
      expect(errors.endsAt).toContain("on or after");
    });

    it("messageMaxLength_matchesApiDto", () => {
      const errors = validateBanner({
        message: "m".repeat(API_LIMITS.BANNER_MESSAGE_MAX + 1),
        startsAt: "2026-01-01T00:00",
        endsAt: "2026-12-31T23:59",
      });
      expect(errors.message).toContain(String(API_LIMITS.BANNER_MESSAGE_MAX));
    });
  });

  it("slugPattern_matchesApiRegex", () => {
    expect(SLUG_PATTERN.test("community-grants")).toBe(true);
    expect(SLUG_PATTERN.test("UPPER")).toBe(false);
  });
});
