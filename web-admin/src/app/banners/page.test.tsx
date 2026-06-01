import { describe, it, expect } from "vitest";
import userEvent from "@testing-library/user-event";
import { renderWithProviders, screen, waitFor } from "@/test/render";
import BannersPage from "@/app/banners/page";
import { bannerEntry } from "@/test/msw/fixtures";

describe("Banners page", () => {
  it("rendersExistingBanner", async () => {
    renderWithProviders(<BannersPage />);
    expect(await screen.findByText(bannerEntry.message)).toBeInTheDocument();
  });

  it("showsDatetimeValidationErrors_whenEndBeforeStart", async () => {
    const user = userEvent.setup();
    renderWithProviders(<BannersPage />);

    await user.click(screen.getByRole("button", { name: "New banner" }));
    await user.type(screen.getByLabelText("Message"), "Maintenance window");
    await user.clear(screen.getByLabelText("Starts"));
    await user.type(screen.getByLabelText("Starts"), "2026-06-15T12:00");
    await user.clear(screen.getByLabelText("Ends"));
    await user.type(screen.getByLabelText("Ends"), "2026-06-01T12:00");

    await user.click(screen.getByRole("button", { name: "Save" }));

    expect(await screen.findByText("End date must be on or after the start date.")).toBeInTheDocument();
  });
});
