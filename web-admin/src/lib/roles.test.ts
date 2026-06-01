import { describe, it, expect } from "vitest";
import {
  canDeleteFaq,
  canManageComms,
  canManagePrograms,
  canPublish,
  canViewAudit,
} from "@/lib/roles";
import {
  adminKeycloak,
  commsEditorKeycloak,
  programManagerKeycloak,
  createMockKeycloak,
} from "@/test/keycloak";

describe("roles", () => {
  it("programManagerCanManagePrograms_only", () => {
    expect(canManagePrograms(programManagerKeycloak)).toBe(true);
    expect(canManageComms(programManagerKeycloak)).toBe(false);
    expect(canPublish(programManagerKeycloak)).toBe(true);
    expect(canViewAudit(programManagerKeycloak)).toBe(false);
    expect(canDeleteFaq(programManagerKeycloak)).toBe(false);
  });

  it("commsEditorCanManageComms_only", () => {
    expect(canManageComms(commsEditorKeycloak)).toBe(true);
    expect(canManagePrograms(commsEditorKeycloak)).toBe(false);
    expect(canPublish(commsEditorKeycloak)).toBe(true);
    expect(canDeleteFaq(commsEditorKeycloak)).toBe(false);
  });

  it("adminHasAuditAndDeleteFaq", () => {
    expect(canViewAudit(adminKeycloak)).toBe(true);
    expect(canManagePrograms(adminKeycloak)).toBe(true);
    expect(canManageComms(adminKeycloak)).toBe(true);
    expect(canDeleteFaq(adminKeycloak)).toBe(true);
  });

  it("userWithNoRoles_hasNoCapabilities", () => {
    const keycloak = createMockKeycloak([]);
    expect(canManagePrograms(keycloak)).toBe(false);
    expect(canManageComms(keycloak)).toBe(false);
    expect(canPublish(keycloak)).toBe(false);
    expect(canViewAudit(keycloak)).toBe(false);
    expect(canDeleteFaq(keycloak)).toBe(false);
  });
});
