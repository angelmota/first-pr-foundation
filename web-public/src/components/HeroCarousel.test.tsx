import { describe, it, expect, vi, beforeEach, afterEach } from "vitest";
import { act } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { render, screen, within } from "@/test/render";
import { HeroCarousel } from "@/components/HeroCarousel";

function carousel() {
  return within(screen.getByLabelText("Featured highlights"));
}

describe("HeroCarousel", () => {
  describe("auto rotation", () => {
    beforeEach(() => {
      vi.useFakeTimers();
    });

    afterEach(() => {
      vi.useRealTimers();
    });

    it("showsFirstSlide_onMount", () => {
      render(<HeroCarousel />);
      expect(carousel().getByText(/Building Stronger/)).toBeInTheDocument();
      expect(carousel().getByRole("link", { name: "Explore programs" })).toHaveAttribute(
        "href",
        "/programs",
      );
    });

    it("advancesSlide_afterInterval", () => {
      render(<HeroCarousel />);

      act(() => {
        vi.advanceTimersByTime(7000);
      });

      expect(carousel().getByText(/Partnerships That/)).toBeInTheDocument();
    });
  });

  it("selectsSlide_whenDotClicked", async () => {
    const user = userEvent.setup();
    render(<HeroCarousel />);

    await user.click(carousel().getByRole("tab", { name: "Slide 3" }));

    expect(carousel().getByText(/Stay Informed on/)).toBeInTheDocument();
    expect(carousel().getByRole("tab", { name: "Slide 3" })).toHaveAttribute(
      "aria-selected",
      "true",
    );
  });

  it("supportsKeyboardFocus_onSlideDots", () => {
    render(<HeroCarousel />);
    const dot = carousel().getByRole("tab", { name: "Slide 2" });
    dot.focus();
    expect(dot).toHaveFocus();
  });
});
