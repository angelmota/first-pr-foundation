import { test, expect } from "@playwright/test";

test.describe("Public site banner", () => {
  test("activeBanner_visibleInTopBar", async ({ page }) => {
    await page.goto("/");

    await expect(
      page.getByText("Spring grant applications open March 1 — visit Programs to learn more."),
    ).toBeVisible({ timeout: 15_000 });
    await expect(page.getByRole("button", { name: "Dismiss" })).toBeVisible();
  });
});
