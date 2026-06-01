import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import Home from "@/app/page";

describe("Home page", () => {
  it("rendersHeroStatsAndProgramCards_whenApiReturnsData", async () => {
    const page = await Home();
    render(page);

    expect(screen.getByText(/Building Stronger/)).toBeInTheDocument();
    expect(screen.getByText("$2.4M+")).toBeInTheDocument();
    expect(screen.getByText("Community Grants Program")).toBeInTheDocument();
    expect(screen.getByText("Spring Grant Cycle Opens March 1")).toBeInTheDocument();
  });
});
