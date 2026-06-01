/** Mirrors server-side jakarta validation on admin write DTOs. */

export type FieldErrors = Record<string, string>;

export const SLUG_PATTERN = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

const TITLE_MAX = 255;
const SLUG_MAX = 120;
const SUMMARY_MAX = 500;
const BODY_MD_MAX = 50_000;
const FAQ_QUESTION_MAX = 500;
const FAQ_CATEGORY_MAX = 64;
const BANNER_MESSAGE_MAX = 500;
const SORT_ORDER_MAX = 9_999;

export function hasFieldErrors(errors: FieldErrors): boolean {
  return Object.keys(errors).length > 0;
}

function required(value: string, field: string, label: string, errors: FieldErrors) {
  if (!value.trim()) {
    errors[field] = `${label} is required.`;
  }
}

function maxLength(
  value: string,
  field: string,
  label: string,
  max: number,
  errors: FieldErrors,
) {
  if (value.length > max) {
    errors[field] = `${label} must be at most ${max} characters.`;
  }
}

export function validateProgramCreate(input: {
  slug: string;
  title: string;
  summary: string;
  bodyMd: string;
}): FieldErrors {
  const errors: FieldErrors = {};
  required(input.slug, "slug", "Slug", errors);
  required(input.title, "title", "Title", errors);
  required(input.summary, "summary", "Summary", errors);
  required(input.bodyMd, "bodyMd", "Body", errors);
  maxLength(input.slug, "slug", "Slug", SLUG_MAX, errors);
  maxLength(input.title, "title", "Title", TITLE_MAX, errors);
  maxLength(input.summary, "summary", "Summary", SUMMARY_MAX, errors);
  maxLength(input.bodyMd, "bodyMd", "Body", BODY_MD_MAX, errors);
  if (input.slug.trim() && !SLUG_PATTERN.test(input.slug.trim())) {
    errors.slug = "Slug must be lowercase kebab-case (e.g. youth-leadership).";
  }
  return errors;
}

export function validateProgramUpdate(input: {
  title: string;
  summary: string;
  bodyMd: string;
}): FieldErrors {
  const errors: FieldErrors = {};
  required(input.title, "title", "Title", errors);
  required(input.summary, "summary", "Summary", errors);
  required(input.bodyMd, "bodyMd", "Body", errors);
  maxLength(input.title, "title", "Title", TITLE_MAX, errors);
  maxLength(input.summary, "summary", "Summary", SUMMARY_MAX, errors);
  maxLength(input.bodyMd, "bodyMd", "Body", BODY_MD_MAX, errors);
  return errors;
}

export function validateAnnouncement(input: {
  title: string;
  bodyMd: string;
}): FieldErrors {
  const errors: FieldErrors = {};
  required(input.title, "title", "Title", errors);
  required(input.bodyMd, "bodyMd", "Body", errors);
  maxLength(input.title, "title", "Title", TITLE_MAX, errors);
  maxLength(input.bodyMd, "bodyMd", "Body", BODY_MD_MAX, errors);
  return errors;
}

export function validateFaq(input: {
  question: string;
  answerMd: string;
  category: string;
  sortOrder: number;
}): FieldErrors {
  const errors: FieldErrors = {};
  required(input.question, "question", "Question", errors);
  required(input.answerMd, "answerMd", "Answer", errors);
  required(input.category, "category", "Category", errors);
  maxLength(input.question, "question", "Question", FAQ_QUESTION_MAX, errors);
  maxLength(input.answerMd, "answerMd", "Answer", BODY_MD_MAX, errors);
  maxLength(input.category, "category", "Category", FAQ_CATEGORY_MAX, errors);
  if (!Number.isFinite(input.sortOrder) || input.sortOrder < 0 || input.sortOrder > SORT_ORDER_MAX) {
    errors.sortOrder = `Sort order must be between 0 and ${SORT_ORDER_MAX}.`;
  }
  return errors;
}

export function validateBanner(input: {
  message: string;
  startsAt: string;
  endsAt: string;
}): FieldErrors {
  const errors: FieldErrors = {};
  required(input.message, "message", "Message", errors);
  maxLength(input.message, "message", "Message", BANNER_MESSAGE_MAX, errors);
  if (!input.startsAt) {
    errors.startsAt = "Start date is required.";
  }
  if (!input.endsAt) {
    errors.endsAt = "End date is required.";
  }
  if (input.startsAt && input.endsAt && new Date(input.startsAt) > new Date(input.endsAt)) {
    errors.endsAt = "End date must be on or after the start date.";
  }
  return errors;
}
