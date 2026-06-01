import { test, expect } from "@playwright/test";

test.describe("Public site smoke", () => {
  test("homepage_loadsWithFoundationBranding", async ({ page }) => {
    await page.goto("/");

    await expect(page.getByRole("link", { name: /First PR Foundation/i }).first()).toBeVisible();
    await expect(page.getByRole("navigation")).toBeVisible();
    await expect(page.getByText("$2.4M+")).toBeVisible();
  });

  test("programsPage_listsPublishedPrograms", async ({ page }) => {
    await page.goto("/programs");

    await expect(page.getByRole("heading", { name: "Community programs" })).toBeVisible();
    await expect(page.getByText("Community Grants Program")).toBeVisible();
  });

  test("programDetailPage_rendersPublishedProgramBody", async ({ page }) => {
    await page.goto("/programs/community-grants");

    await expect(
      page.getByRole("heading", { name: "Community Grants Program" }),
    ).toBeVisible();
    await expect(page.getByRole("heading", { name: "Overview" })).toBeVisible();
    await expect(page.getByText(/program committee/i)).toBeVisible();
  });
});
