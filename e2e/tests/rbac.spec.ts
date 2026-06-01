import { test, expect } from "@playwright/test";
import { loginAs } from "../support/auth";
import { USERS } from "../support/env";

test.describe("Admin RBAC", () => {
  test("programManager_cannotSeeAnnouncementsNav", async ({ page }) => {
    await loginAs(page, USERS.programManager);

    await expect(page.getByRole("heading", { name: "Dashboard" })).toBeVisible();
    const nav = page.getByRole("navigation");
    await expect(nav.getByRole("link", { name: "Programs" })).toBeVisible();
    await expect(nav.getByRole("link", { name: "Announcements" })).toHaveCount(0);
    await expect(nav.getByRole("link", { name: "FAQs" })).toHaveCount(0);
  });
});
