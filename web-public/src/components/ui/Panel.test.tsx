import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import { Panel } from "@/components/ui/Panel";

describe("Panel", () => {
  it("rendersChildren_withPanelStyling", () => {
    render(
      <Panel padding="sm">
        Program content
      </Panel>,
    );

    const panel = screen.getByText("Program content");
    expect(panel).toBeInTheDocument();
    expect(panel.className).toContain("rounded-2xl");
    expect(panel.className).toContain("p-5");
  });

  it("appliesLargePadding_andHoverClasses", () => {
    render(
      <Panel padding="lg" hover>
        Hover panel
      </Panel>,
    );

    const panel = screen.getByText("Hover panel");
    expect(panel.className).toContain("p-8");
    expect(panel.className).toContain("hover:-translate-y-0.5");
  });
});
