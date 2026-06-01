import type { Page } from "@playwright/test";
import { ADMIN_BASE_URL, DEMO_PASSWORD } from "./env";

/** Log in through the Keycloak form and wait for the admin app. */
export async function loginAs(page: Page, email: string, password = DEMO_PASSWORD) {
  await page.goto(`${ADMIN_BASE_URL}/`);
  await page.waitForURL(/realms\/first-pr-foundation/, { timeout: 30_000 });
  await page.locator('input[name="username"]').fill(email);
  await page.locator('input[name="password"]').fill(password);
  await page.locator("#kc-login, input[type='submit']").first().click();
  await page.waitForURL(`${ADMIN_BASE_URL}/**`, { timeout: 30_000 });
}
