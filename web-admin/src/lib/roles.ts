import Keycloak from "keycloak-js";

export const ROLES = {
  programManager: "program_manager",
  commsEditor: "comms_editor",
  publisher: "publisher",
  admin: "admin",
} as const;

export function getRealmRoles(keycloak: Keycloak): string[] {
  const parsed = keycloak.tokenParsed as
    | { realm_access?: { roles?: string[] } }
    | undefined;
  return parsed?.realm_access?.roles ?? [];
}

export function hasAnyRole(keycloak: Keycloak, ...roles: string[]): boolean {
  const userRoles = getRealmRoles(keycloak);
  return roles.some((role) => userRoles.includes(role));
}

export function canManagePrograms(keycloak: Keycloak): boolean {
  return hasAnyRole(keycloak, ROLES.programManager, ROLES.admin);
}

export function canManageComms(keycloak: Keycloak): boolean {
  return hasAnyRole(keycloak, ROLES.commsEditor, ROLES.admin);
}

export function canPublish(keycloak: Keycloak): boolean {
  return hasAnyRole(keycloak, ROLES.publisher, ROLES.admin);
}

export function canViewAudit(keycloak: Keycloak): boolean {
  return hasAnyRole(keycloak, ROLES.admin);
}

export function canDeleteFaq(keycloak: Keycloak): boolean {
  return hasAnyRole(keycloak, ROLES.admin);
}
