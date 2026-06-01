import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import FaqPage from "@/app/faq/page";
import { faqEntry } from "@/test/msw/fixtures";

describe("FAQ page", () => {
  it("groupsFaqsByCategory", async () => {
    const page = await FaqPage();
    render(page);

    expect(screen.getByRole("heading", { level: 1, name: "Frequently asked questions" })).toBeInTheDocument();
    expect(screen.getByRole("heading", { level: 2, name: faqEntry.category })).toBeInTheDocument();
    expect(screen.getByRole("heading", { level: 3, name: faqEntry.question })).toBeInTheDocument();
    expect(screen.getByText("Registered 501(c)(3) organizations.")).toBeInTheDocument();
  });
});
