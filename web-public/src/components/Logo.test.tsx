import { describe, it, expect } from "vitest";
import { render, screen, within } from "@/test/render";
import { Logo } from "@/components/Logo";

describe("Logo", () => {
  it("rendersFullWordmark_withHomeLink", () => {
    render(<Logo variant="full" />);

    const link = screen.getByRole("link");
    expect(link).toHaveAttribute("href", "/");
    expect(screen.getByText(/First/)).toBeInTheDocument();
    expect(screen.getByText(/Foundation/)).toBeInTheDocument();
  });

  it("rendersMarkVariant_withoutWordmark", () => {
    const { container } = render(<Logo variant="mark" href="/" />);

    expect(container.textContent).not.toMatch(/Foundation/);
    expect(within(container).getByRole("link")).toBeInTheDocument();
  });

  it("usesCustomHref_whenProvided", () => {
    const { getByRole } = render(<Logo href="/programs" />);
    expect(getByRole("link")).toHaveAttribute("href", "/programs");
  });

  it("showsTagline_whenEnabled", () => {
    render(<Logo showTagline />);
    expect(screen.getByText(/Grants, partnerships, and public education/)).toBeInTheDocument();
  });
});
