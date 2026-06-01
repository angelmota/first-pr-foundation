import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import NewsPage from "@/app/news/page";
import { server } from "@/test/msw/server";
import { http, HttpResponse } from "msw";
import { API_BASE } from "@/test/msw/handlers";

describe("News page", () => {
  it("rendersAnnouncementList_fromApi", async () => {
    const page = await NewsPage();
    render(page);

    expect(screen.getByRole("heading", { level: 1, name: "News" })).toBeInTheDocument();
    expect(screen.getByText("Spring Grant Cycle Opens March 1")).toBeInTheDocument();
    expect(screen.getByText("Pinned")).toBeInTheDocument();
  });

  it("showsEmptyState_whenNoAnnouncements", async () => {
    server.use(http.get(`${API_BASE}/api/v1/public/announcements`, () => HttpResponse.json([])));
    const page = await NewsPage();
    render(page);

    expect(screen.getByText("No announcements yet.")).toBeInTheDocument();
  });
});
