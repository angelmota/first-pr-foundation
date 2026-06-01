import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import { PageHeader } from "@/components/ui/PageHeader";
import { ButtonLink } from "@/components/ui/ButtonLink";

describe("PageHeader", () => {
  it("rendersTitleAndOptionalFields", () => {
    render(
      <PageHeader
        eyebrow="Our programs"
        title="Community programs"
        description="Grants and education initiatives."
        action={<ButtonLink href="/programs">Browse</ButtonLink>}
      />,
    );

    expect(screen.getByText("Our programs")).toHaveClass("uppercase");
    expect(screen.getByRole("heading", { level: 1, name: "Community programs" })).toBeInTheDocument();
    expect(screen.getByText("Grants and education initiatives.")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Browse" })).toHaveAttribute("href", "/programs");
  });
});
