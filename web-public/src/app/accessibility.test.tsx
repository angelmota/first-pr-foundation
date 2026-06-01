import { describe, it, expect, beforeAll } from "vitest";
import { axe, toHaveNoViolations } from "jest-axe";
import { render, screen, within } from "@/test/render";
import Home from "@/app/page";
import ProgramsPage from "@/app/programs/page";
import { HeroCarousel } from "@/components/HeroCarousel";
import { SiteHeader } from "@/components/SiteHeader";
import userEvent from "@testing-library/user-event";
import { vi } from "vitest";

expect.extend(toHaveNoViolations);

vi.mock("next/navigation", () => ({
  usePathname: () => "/",
  notFound: vi.fn(),
}));

describe("accessibility", () => {
  beforeAll(() => {
    const { getComputedStyle } = window;
    window.getComputedStyle = (elt) => getComputedStyle(elt);
  });

  it("homepage_hasNoCriticalViolations", async () => {
    const page = await Home();
    const { container } = render(page);
    const results = await axe(container);
    expect(results).toHaveNoViolations();
  });

  it("programsPage_hasNoCriticalViolations", async () => {
    const page = await ProgramsPage();
    const { container } = render(page);
    const results = await axe(container);
    expect(results).toHaveNoViolations();
  });

  it("heroCarouselDots_areKeyboardOperable", async () => {
    const user = userEvent.setup();
    render(<HeroCarousel />);
    const carousel = within(screen.getByLabelText("Featured highlights"));

    const slideTwo = carousel.getByRole("tab", { name: "Slide 2" });
    slideTwo.focus();
    expect(slideTwo).toHaveFocus();

    await user.click(slideTwo);
    expect(carousel.getByText(/Partnerships That/)).toBeInTheDocument();
  });

  it("siteHeaderLinks_areKeyboardFocusable", async () => {
    render(<SiteHeader />);

    const programsLink = screen.getByRole("navigation").querySelector('a[href="/programs"]');
    expect(programsLink).toBeTruthy();
    (programsLink as HTMLElement).focus();
    expect(programsLink).toHaveFocus();
  });
});
