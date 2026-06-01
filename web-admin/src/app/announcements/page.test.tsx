import { describe, it, expect } from "vitest";
import userEvent from "@testing-library/user-event";
import { renderWithProviders, screen, waitFor } from "@/test/render";
import AnnouncementsPage from "@/app/announcements/page";
import { server } from "@/test/msw/server";
import { emptyAnnouncementsHandler } from "@/test/msw/handlers";
import { announcementDetail } from "@/test/msw/fixtures";

describe("Announcements page", () => {
  it("rendersAnnouncementTable", async () => {
    renderWithProviders(<AnnouncementsPage />);

    expect(await screen.findByText(announcementDetail.title)).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "New announcement" })).toHaveAttribute(
      "href",
      "/announcements/new",
    );
  });

  it("showsEmptyState_whenNoAnnouncements", async () => {
    server.use(emptyAnnouncementsHandler());
    renderWithProviders(<AnnouncementsPage />);

    expect(await screen.findByText("No announcements yet.")).toBeInTheDocument();
  });
});

describe("New announcement page", () => {
  it("blocksSubmit_whenTitleMissing", async () => {
    const user = userEvent.setup();
    const NewAnnouncementPage = (await import("@/app/announcements/new/page")).default;
    renderWithProviders(<NewAnnouncementPage />);

    await user.click(screen.getByRole("button", { name: "Create draft" }));

    expect(await screen.findByText("Title is required.")).toBeInTheDocument();
    expect(screen.getByText("Body is required.")).toBeInTheDocument();
  });
});
