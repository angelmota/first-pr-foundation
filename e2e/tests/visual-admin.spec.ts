import { test, expect } from "@playwright/test";

test.describe("Visual regression — admin site", () => {
  test("dashboard_matchesSnapshot", async ({ page }) => {
    await page.goto("/");
    await expect(page.getByRole("heading", { name: "Dashboard" })).toBeVisible();
    await page.waitForLoadState("networkidle");

    await expect(page).toHaveScreenshot("admin-dashboard.png", {
      maxDiffPixelRatio: 0.05,
      animations: "disabled",
      mask: [page.locator("dd").filter({ hasText: /@fpr\.demo/ })],
    });
  });
});
