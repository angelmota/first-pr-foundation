import { test, expect } from "@playwright/test";
import { PUBLIC_BASE_URL } from "../support/env";

test.describe("Publish flow", () => {
  test("createDraftAnnouncement_publishAppearsOnPublicNews", async ({ page, context }) => {
    test.setTimeout(120_000);

    const uniqueTitle = `E2E publish ${Date.now()}`;

    await page.goto("/announcements/new");
    await page.getByLabel("Title").fill(uniqueTitle);
    await page.getByLabel("Body (Markdown)").fill("## E2E\n\nPublished by Playwright smoke test.");
    await page.getByRole("button", { name: "Create draft" }).click();

    await expect(page.getByRole("heading", { name: "Edit announcement" })).toBeVisible({
      timeout: 15_000,
    });
    await page.getByRole("button", { name: "Publish" }).click();
    await expect(page.getByText("Published. Audit and email may take a few seconds.")).toBeVisible({
      timeout: 15_000,
    });

    const publicPage = await context.newPage();
    await expect
      .poll(
        async () => {
          await publicPage.goto(`${PUBLIC_BASE_URL}/news`);
          return publicPage.getByText(uniqueTitle).isVisible();
        },
        { timeout: 30_000, intervals: [2_000] },
      )
      .toBe(true);

    await publicPage.close();
  });
});
