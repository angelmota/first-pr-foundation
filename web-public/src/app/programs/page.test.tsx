import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import ProgramsPage from "@/app/programs/page";
import { server } from "@/test/msw/server";
import { emptyProgramsHandler } from "@/test/msw/handlers";

describe("Programs page", () => {
  it("rendersProgramCards_fromApi", async () => {
    const page = await ProgramsPage();
    render(page);

    expect(screen.getByRole("heading", { level: 1, name: "Community programs" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: /Community Grants Program/ })).toHaveAttribute(
      "href",
      "/programs/community-grants",
    );
  });

  it("showsEmptyState_whenNoPrograms", async () => {
    server.use(emptyProgramsHandler());
    const page = await ProgramsPage();
    render(page);

    expect(screen.getByText("No published programs yet.")).toBeInTheDocument();
  });
});
