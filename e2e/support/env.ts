export const PUBLIC_BASE_URL = process.env.PUBLIC_BASE_URL ?? "http://localhost:3000";
export const ADMIN_BASE_URL = process.env.ADMIN_BASE_URL ?? "http://localhost:3001";
export const API_BASE_URL = process.env.API_BASE_URL ?? "http://localhost:8080";
export const KEYCLOAK_BASE_URL = process.env.KEYCLOAK_BASE_URL ?? "http://localhost:8180";

export const DEMO_PASSWORD = "demo";

export const USERS = {
  editor: "editor@fpr.demo",
  programManager: "pm@fpr.demo",
  admin: "admin@fpr.demo",
} as const;
