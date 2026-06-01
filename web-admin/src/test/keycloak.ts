import type Keycloak from "keycloak-js";
import { vi } from "vitest";

export function createMockKeycloak(
  roles: string[],
  options?: { authenticated?: boolean; email?: string },
): Keycloak {
  const authenticated = options?.authenticated ?? true;
  return {
    authenticated,
    token: authenticated ? "test-token" : undefined,
    tokenParsed: authenticated
      ? {
          email: options?.email ?? "admin@fpr.demo",
          realm_access: { roles },
        }
      : undefined,
    login: vi.fn(),
    logout: vi.fn(),
    updateToken: vi.fn().mockResolvedValue(true),
  } as unknown as Keycloak;
}

export const unauthenticatedKeycloak = createMockKeycloak([], { authenticated: false });

export const programManagerKeycloak = createMockKeycloak(["program_manager", "publisher"]);
export const commsEditorKeycloak = createMockKeycloak(["comms_editor", "publisher"]);
export const adminKeycloak = createMockKeycloak(["admin"]);
