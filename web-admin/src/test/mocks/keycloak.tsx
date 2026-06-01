import type { ReactNode } from "react";
import type Keycloak from "keycloak-js";
import { vi } from "vitest";

const keycloakMockState = vi.hoisted(() => ({
  keycloak: null as Keycloak | null,
  initialized: true,
}));

vi.mock("@react-keycloak/web", () => ({
  useKeycloak: () => ({
    keycloak: keycloakMockState.keycloak,
    initialized: keycloakMockState.initialized,
  }),
  ReactKeycloakProvider: ({ children }: { children: ReactNode }) => children,
}));

export function setKeycloakMock(keycloak: Keycloak, initialized = true) {
  keycloakMockState.keycloak = keycloak;
  keycloakMockState.initialized = initialized;
}

export function resetKeycloakMock(keycloak: Keycloak) {
  keycloakMockState.keycloak = keycloak;
  keycloakMockState.initialized = true;
}
