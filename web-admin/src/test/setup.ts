import "@testing-library/jest-dom/vitest";
import { cleanup } from "@testing-library/react";
import { afterAll, afterEach, beforeAll } from "vitest";
import { server } from "./msw/server";
import { resetKeycloakMock, setKeycloakMock } from "./mocks/keycloak";
import "./mocks/next";
import { adminKeycloak } from "./keycloak";

process.env.NEXT_PUBLIC_API_URL = "http://localhost:8080";

beforeAll(() => {
  setKeycloakMock(adminKeycloak);
  server.listen({ onUnhandledRequest: "error" });
});
afterEach(() => {
  cleanup();
  resetKeycloakMock(adminKeycloak);
  server.resetHandlers();
});
afterAll(() => server.close());
