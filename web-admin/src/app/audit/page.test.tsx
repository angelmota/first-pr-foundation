import { describe, it, expect } from "vitest";
import userEvent from "@testing-library/user-event";
import { renderWithProviders, screen, waitFor } from "@/test/render";
import AuditPage from "@/app/audit/page";
import { auditEvent } from "@/test/msw/fixtures";

describe("Audit page", () => {
  it("rendersAuditRows_andPaginationControls", async () => {
    renderWithProviders(<AuditPage />);

    expect(await screen.findByText(auditEvent.action)).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Previous" })).toBeDisabled();
    expect(screen.getByRole("button", { name: "Next" })).toBeEnabled();
    expect(screen.getByText("Page 1 of 2")).toBeInTheDocument();
  });

  it("loadsNextPage_whenNextClicked", async () => {
    const user = userEvent.setup();
    renderWithProviders(<AuditPage />);

    await screen.findByText(auditEvent.action);
    await user.click(screen.getByRole("button", { name: "Next" }));

    await waitFor(() => {
      expect(screen.getByText("FAQ_CREATED")).toBeInTheDocument();
      expect(screen.getByText("Page 2 of 2")).toBeInTheDocument();
    });
    expect(screen.getByRole("button", { name: "Next" })).toBeDisabled();
  });
});
