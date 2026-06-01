import { describe, it, expect } from "vitest";
import { renderWithProviders, screen, waitFor } from "@/test/render";
import AdminDashboard from "@/components/AdminDashboard";
import {
  adminKeycloak,
  commsEditorKeycloak,
  programManagerKeycloak,
} from "@/test/keycloak";

describe("AdminDashboard", () => {
  it("showsProgramQuickLinks_forProgramManager", async () => {
    renderWithProviders(<AdminDashboard />, {
      keycloak: programManagerKeycloak,
    });

    expect(await screen.findByRole("link", { name: "Manage programs" })).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Manage announcements" })).not.toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "View audit log" })).not.toBeInTheDocument();
  });

  it("showsCommsQuickLinks_forCommsEditor", async () => {
    renderWithProviders(<AdminDashboard />, { keycloak: commsEditorKeycloak });

    await waitFor(() => {
      expect(screen.getByRole("link", { name: "Manage announcements" })).toBeInTheDocument();
    });
    expect(screen.queryByRole("link", { name: "Manage programs" })).not.toBeInTheDocument();
  });

  it("showsAuditQuickLink_forAdmin", async () => {
    renderWithProviders(<AdminDashboard />, { keycloak: adminKeycloak });

    expect(await screen.findByRole("link", { name: "View audit log" })).toBeInTheDocument();
  });
});
