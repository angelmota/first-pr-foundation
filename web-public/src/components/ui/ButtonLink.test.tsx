import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import { ButtonLink } from "@/components/ui/ButtonLink";

describe("ButtonLink", () => {
  it("rendersPrimaryVariant_byDefault", () => {
    render(<ButtonLink href="/programs">Explore</ButtonLink>);
    const link = screen.getByRole("link", { name: "Explore" });
    expect(link).toHaveAttribute("href", "/programs");
    expect(link.className).toContain("bg-teal-800");
  });

  it("rendersSecondaryVariant", () => {
    render(
      <ButtonLink href="/news" variant="secondary">
        News
      </ButtonLink>,
    );
    expect(screen.getByRole("link", { name: "News" }).className).toContain("border");
  });

  it("rendersGhostVariant", () => {
    render(
      <ButtonLink href="/faq" variant="ghost">
        FAQ
      </ButtonLink>,
    );
    expect(screen.getByRole("link", { name: "FAQ" }).className).toContain("text-teal-800");
  });
});
