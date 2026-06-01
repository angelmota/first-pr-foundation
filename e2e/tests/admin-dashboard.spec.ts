import { test, expect } from "@playwright/test";

test.describe("Admin auth", () => {
  test("editorSeesDashboard_afterKeycloakLogin", async ({ page }) => {
    await page.goto("/");

    await expect(page.getByRole("heading", { name: "Dashboard" })).toBeVisible();
    await expect(page.getByText("Signed in as")).toBeVisible();
    await expect(page.getByText("editor@fpr.demo")).toBeVisible();
    await expect(page.getByRole("link", { name: "Manage announcements" })).toBeVisible();
  });
});
