import { defineConfig, devices } from "@playwright/test";
import { ADMIN_BASE_URL, PUBLIC_BASE_URL } from "./support/env";

export default defineConfig({
  testDir: "./tests",
  globalSetup: "./global-setup.ts",
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  workers: process.env.CI ? 1 : undefined,
  timeout: 60_000,
  snapshotPathTemplate: "{testDir}/{testFilePath}-snapshots/{arg}{ext}",
  reporter: [["list"], ["html", { open: "never" }]],
  expect: {
    toHaveScreenshot: {
      maxDiffPixelRatio: 0.05,
      animations: "disabled",
    },
  },
  use: {
    trace: "on-first-retry",
    screenshot: "only-on-failure",
  },
  projects: [
    {
      name: "setup",
      testDir: ".",
      testMatch: /auth\.setup\.ts/,
      use: {
        baseURL: ADMIN_BASE_URL,
        ...devices["Desktop Chrome"],
      },
    },
    {
      name: "public",
      testMatch: /public-.*\.spec\.ts/,
      use: {
        baseURL: PUBLIC_BASE_URL,
        ...devices["Desktop Chrome"],
      },
    },
    {
      name: "admin",
      testMatch: /admin-.*\.spec\.ts|publish-flow\.spec\.ts/,
      use: {
        baseURL: ADMIN_BASE_URL,
        storageState: "playwright/.auth/editor.json",
        ...devices["Desktop Chrome"],
      },
      dependencies: ["setup"],
    },
    {
      name: "admin-rbac",
      testMatch: /rbac\.spec\.ts/,
      use: {
        baseURL: ADMIN_BASE_URL,
        ...devices["Desktop Chrome"],
      },
    },
    {
      name: "visual-public",
      testMatch: /visual-public\.spec\.ts/,
      use: {
        baseURL: PUBLIC_BASE_URL,
        viewport: { width: 1280, height: 720 },
        ...devices["Desktop Chrome"],
      },
    },
    {
      name: "visual-admin",
      testMatch: /visual-admin\.spec\.ts/,
      use: {
        baseURL: ADMIN_BASE_URL,
        storageState: "playwright/.auth/editor.json",
        viewport: { width: 1280, height: 720 },
        ...devices["Desktop Chrome"],
      },
      dependencies: ["setup"],
    },
  ],
});
