import { execSync } from "node:child_process";
import path from "node:path";
import type { FullConfig } from "@playwright/test";
import { API_BASE_URL, ADMIN_BASE_URL, KEYCLOAK_BASE_URL, PUBLIC_BASE_URL } from "./support/env";

const repoRoot = path.resolve(process.cwd(), "..");

async function waitForOk(url: string, label: string, attempts = 90): Promise<void> {
  for (let attempt = 0; attempt < attempts; attempt++) {
    try {
      const response = await fetch(url);
      if (response.ok) {
        console.log(`[e2e setup] ${label} ready (${url})`);
        return;
      }
    } catch {
      // retry
    }
    await new Promise((resolve) => setTimeout(resolve, 2_000));
  }
  throw new Error(`[e2e setup] Timed out waiting for ${label} at ${url}`);
}

export default async function globalSetup(_config: FullConfig) {
  if (process.env.E2E_START_STACK === "true") {
    console.log("[e2e setup] Starting Docker stack…");
    execSync("docker compose up -d --wait", { cwd: repoRoot, stdio: "inherit" });
  }

  await waitForOk(`${API_BASE_URL}/actuator/health`, "API");
  await waitForOk(
    `${KEYCLOAK_BASE_URL}/realms/first-pr-foundation`,
    "Keycloak",
  );
  await waitForOk(PUBLIC_BASE_URL, "web-public");
  await waitForOk(ADMIN_BASE_URL, "web-admin");
}
