"use client";

import { ReactKeycloakProvider } from "@react-keycloak/web";
import Keycloak from "keycloak-js";
import { useMemo } from "react";

export function KeycloakProvider({ children }: { children: React.ReactNode }) {
  const keycloak = useMemo(
    () =>
      new Keycloak({
        url: process.env.NEXT_PUBLIC_KEYCLOAK_URL ?? "http://localhost:8180",
        realm: process.env.NEXT_PUBLIC_KEYCLOAK_REALM ?? "first-pr-foundation",
        clientId:
          process.env.NEXT_PUBLIC_KEYCLOAK_CLIENT_ID ?? "fpr-admin",
      }),
    [],
  );

  return (
    <ReactKeycloakProvider
      authClient={keycloak}
      initOptions={{
        onLoad: "check-sso",
        checkLoginIframe: false,
        pkceMethod: "S256",
      }}
    >
      {children}
    </ReactKeycloakProvider>
  );
}
