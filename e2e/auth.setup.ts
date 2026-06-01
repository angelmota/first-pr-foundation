import { test as setup, expect } from "@playwright/test";
import { loginAs } from "./support/auth";
import { USERS } from "./support/env";

const editorAuthFile = "playwright/.auth/editor.json";

setup("authenticate as comms editor", async ({ page }) => {
  await loginAs(page, USERS.editor);
  await expect(page.getByRole("heading", { name: "Dashboard" })).toBeVisible();
  await page.context().storageState({ path: editorAuthFile });
});
