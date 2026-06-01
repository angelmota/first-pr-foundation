import { render, type RenderOptions } from "@testing-library/react";
import type Keycloak from "keycloak-js";
import type { ReactElement } from "react";
import { adminKeycloak } from "./keycloak";
import { setKeycloakMock } from "./mocks/keycloak";

export function renderWithProviders(
  ui: ReactElement,
  options?: Omit<RenderOptions, "wrapper"> & { keycloak?: Keycloak; initialized?: boolean },
) {
  const keycloak = options?.keycloak ?? adminKeycloak;
  setKeycloakMock(keycloak, options?.initialized ?? true);
  const { keycloak: _ignored, initialized: _init, ...renderOptions } = options ?? {};
  return render(ui, renderOptions);
}

export * from "@testing-library/react";
