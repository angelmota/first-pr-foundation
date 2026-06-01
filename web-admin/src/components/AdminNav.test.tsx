import { describe, it, expect, vi } from "vitest";
import { renderWithProviders, screen, within } from "@/test/render";
import { AdminNav } from "@/components/AdminNav";
import {
  adminKeycloak,
  commsEditorKeycloak,
  programManagerKeycloak,
  unauthenticatedKeycloak,
} from "@/test/keycloak";
import { setKeycloakMock } from "@/test/mocks/keycloak";

describe("AdminNav", () => {
  it("showsProgramLinks_forProgramManager", () => {
    renderWithProviders(<AdminNav />, { keycloak: programManagerKeycloak });
    const nav = screen.getByRole("navigation");

    expect(within(nav).getByRole("link", { name: "Programs" })).toBeInTheDocument();
    expect(within(nav).queryByRole("link", { name: "Announcements" })).not.toBeInTheDocument();
    expect(within(nav).queryByRole("link", { name: "Audit" })).not.toBeInTheDocument();
  });

  it("showsCommsLinks_forCommsEditor", () => {
    renderWithProviders(<AdminNav />, { keycloak: commsEditorKeycloak });
    const nav = screen.getByRole("navigation");

    expect(within(nav).getByRole("link", { name: "Announcements" })).toBeInTheDocument();
    expect(within(nav).getByRole("link", { name: "FAQs" })).toBeInTheDocument();
    expect(within(nav).queryByRole("link", { name: "Programs" })).not.toBeInTheDocument();
  });

  it("showsAuditLink_forAdmin", () => {
    renderWithProviders(<AdminNav />, { keycloak: adminKeycloak });
    expect(screen.getByRole("link", { name: "Audit" })).toBeInTheDocument();
  });

  it("rendersNothing_whenUnauthenticated", () => {
    setKeycloakMock(unauthenticatedKeycloak, true);
    renderWithProviders(<AdminNav />, { keycloak: unauthenticatedKeycloak });
    expect(screen.queryByRole("navigation")).not.toBeInTheDocument();
  });

  it("callsLogout_whenSignOutClicked", async () => {
    const user = (await import("@testing-library/user-event")).default.setup();
    renderWithProviders(<AdminNav />, { keycloak: adminKeycloak });

    await user.click(screen.getByRole("button", { name: "Sign out" }));
    expect(vi.mocked(adminKeycloak.logout)).toHaveBeenCalled();
  });
});
