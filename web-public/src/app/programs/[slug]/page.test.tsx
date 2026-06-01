import { describe, it, expect } from "vitest";
import ProgramDetailPage from "@/app/programs/[slug]/page";
import { notFoundMock } from "@/test/mocks/next";
import { programDetail } from "@/test/msw/fixtures";

describe("Program detail page", () => {
  it("rendersMarkdownBody_forPublishedProgram", async () => {
    const page = await ProgramDetailPage({ params: { slug: programDetail.slug } });
    const { render, screen } = await import("@/test/render");
    render(page);

    expect(screen.getByRole("heading", { level: 1, name: programDetail.title })).toBeInTheDocument();
    expect(screen.getByRole("heading", { level: 2, name: "Overview" })).toBeInTheDocument();
    expect(screen.getByText(/community grants/)).toBeInTheDocument();
  });

  it("callsNotFound_forMissingSlug", async () => {
    notFoundMock.mockClear();
    await expect(
      ProgramDetailPage({ params: { slug: "missing-program" } }),
    ).rejects.toThrow("NEXT_NOT_FOUND");
    expect(notFoundMock).toHaveBeenCalled();
  });
});
