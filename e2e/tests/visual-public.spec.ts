import { test, expect } from "@playwright/test";

test.describe("Visual regression — public site", () => {
  test("homepage_matchesSnapshot", async ({ page }) => {
    await page.goto("/");
    await page.waitForLoadState("networkidle");

    const dismiss = page.getByRole("button", { name: "Dismiss" });
    if (await dismiss.isVisible()) {
      await dismiss.click();
    }

    await expect(page).toHaveScreenshot("public-homepage.png", {
      fullPage: true,
      maxDiffPixelRatio: 0.05,
      animations: "disabled",
      mask: [
        page.locator('[aria-roledescription="carousel"]'),
        page.getByRole("navigation").locator("a").filter({ hasText: /News|FAQ/ }),
      ],
    });
  });
});
