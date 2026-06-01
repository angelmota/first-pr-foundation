import { describe, it, expect, vi } from "vitest";
import { renderWithProviders, screen } from "@/test/render";
import {
  AdminShell,
  PageHeader,
  PrimaryButton,
  StatusBadge,
} from "@/components/AdminShell";
import { Panel } from "@/components/ui/Panel";
import { unauthenticatedKeycloak } from "@/test/keycloak";

describe("AdminShell", () => {
  it("rendersChildren_whenAuthenticated", () => {
    renderWithProviders(
      <AdminShell>
        <p>Protected content</p>
      </AdminShell>,
    );
    expect(screen.getByText("Protected content")).toBeInTheDocument();
  });

  it("showsConnectingSkeleton_beforeInitialized", () => {
    renderWithProviders(
      <AdminShell>
        <p>Protected content</p>
      </AdminShell>,
      { initialized: false },
    );
    expect(screen.getByText("Connecting to Keycloak…")).toBeInTheDocument();
  });

  it("redirectsToLogin_whenUnauthenticated", () => {
    renderWithProviders(
      <AdminShell>
        <p>Protected content</p>
      </AdminShell>,
      { keycloak: unauthenticatedKeycloak },
    );
    expect(screen.getByText("Redirecting to login…")).toBeInTheDocument();
    expect(vi.mocked(unauthenticatedKeycloak.login)).toHaveBeenCalled();
  });
});

describe("StatusBadge", () => {
  it("appliesDraftPublishedArchivedStyles", () => {
    const { rerender } = renderWithProviders(<StatusBadge status="DRAFT" />);
    expect(screen.getByText("DRAFT").className).toContain("bg-amber-50");

    rerender(<StatusBadge status="PUBLISHED" />);
    expect(screen.getByText("PUBLISHED").className).toContain("bg-emerald-50");

    rerender(<StatusBadge status="ARCHIVED" />);
    expect(screen.getByText("ARCHIVED").className).toContain("bg-slate-100");
  });
});

describe("PageHeader", () => {
  it("rendersTitleDescriptionAndAction", () => {
    renderWithProviders(
      <PageHeader
        title="Programs"
        description="Manage program pages."
        action={<PrimaryButton href="/programs/new">New program</PrimaryButton>}
      />,
    );

    expect(screen.getByRole("heading", { level: 1, name: "Programs" })).toBeInTheDocument();
    expect(screen.getByText("Manage program pages.")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "New program" })).toHaveAttribute(
      "href",
      "/programs/new",
    );
  });
});

describe("PrimaryButton", () => {
  it("rendersLinkOrSubmitButton", () => {
    const { rerender } = renderWithProviders(
      <PrimaryButton href="/programs/new">New program</PrimaryButton>,
    );
    expect(screen.getByRole("link", { name: "New program" })).toHaveClass("btn-primary");

    rerender(
      <PrimaryButton type="submit" disabled>
        Save
      </PrimaryButton>,
    );
    expect(screen.getByRole("button", { name: "Save" })).toBeDisabled();
  });
});

describe("Panel", () => {
  it("rendersWithPaddingVariant", () => {
    renderWithProviders(
      <Panel padding="lg">
        Panel body
      </Panel>,
    );
    expect(screen.getByText("Panel body").className).toContain("p-8");
  });
});
