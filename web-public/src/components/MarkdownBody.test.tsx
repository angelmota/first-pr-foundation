import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import { MarkdownBody } from "@/components/MarkdownBody";

describe("MarkdownBody", () => {
  it("rendersHeadingsAndStrongText", () => {
    render(<MarkdownBody content={"## Program overview\n\n**Bold claim** about impact."} />);

    expect(screen.getByRole("heading", { level: 2, name: "Program overview" })).toBeInTheDocument();
    expect(screen.getByText("Bold claim")).toHaveClass("font-semibold");
  });

  it("rendersLists_andLinks", () => {
    render(
      <MarkdownBody
        content={"Resources:\n\n- [Grant FAQ](/faq)\n- Local partners"}
      />,
    );

    expect(screen.getByRole("link", { name: "Grant FAQ" })).toHaveAttribute("href", "/faq");
    expect(screen.getByText("Local partners")).toBeInTheDocument();
  });
});
