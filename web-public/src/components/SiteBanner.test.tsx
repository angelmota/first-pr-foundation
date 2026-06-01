import { describe, it, expect } from "vitest";
import { render, screen, waitFor, within } from "@/test/render";
import userEvent from "@testing-library/user-event";
import { SiteBanner } from "@/components/SiteBanner";
import { server } from "@/test/msw/server";
import { activeBannerHandler, bannerErrorHandler } from "@/test/msw/handlers";
import { activeBanner } from "@/test/msw/fixtures";

describe("SiteBanner", () => {
  it("showsLoadingSkeleton_initially", () => {
    render(<SiteBanner />);
    expect(screen.getByRole("status", { name: "Loading site banner" })).toBeInTheDocument();
  });

  it("rendersBannerMessage_whenApiReturnsActiveBanner", async () => {
    server.use(activeBannerHandler());
    render(<SiteBanner />);

    expect(await screen.findByText(activeBanner.message)).toBeInTheDocument();
  });

  it("hidesBanner_whenDismissClicked", async () => {
    server.use(activeBannerHandler());
    const user = userEvent.setup();
    const { container } = render(<SiteBanner />);

    const view = within(container);
    expect(await view.findByText(activeBanner.message)).toBeInTheDocument();

    await user.click(view.getByRole("button", { name: "Dismiss" }));
    expect(view.queryByText(activeBanner.message)).not.toBeInTheDocument();
  });

  it("rendersNothing_whenFetchFails", async () => {
    server.use(bannerErrorHandler());
    const { container } = render(<SiteBanner />);
    const view = within(container);

    await waitFor(() => {
      expect(view.queryByRole("status", { name: "Loading site banner" })).not.toBeInTheDocument();
    });
    expect(view.queryByRole("button", { name: "Dismiss" })).not.toBeInTheDocument();
  });
});
