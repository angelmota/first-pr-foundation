import { describe, it, expect } from "vitest";
import { render, screen, within } from "@/test/render";
import {
  BannerSkeleton,
  CardListSkeleton,
  FaqSkeleton,
  HomeSkeleton,
  NewsListSkeleton,
  PageHeaderSkeleton,
  PageHeroSkeleton,
  ProgramDetailSkeleton,
} from "@/components/LoadingSkeletons";

describe("LoadingSkeletons", () => {
  it("exposesAccessibleStatus_onBannerSkeleton", () => {
    render(<BannerSkeleton />);
    expect(screen.getByRole("status", { name: "Loading site banner" })).toBeInTheDocument();
  });

  it("exposesAccessibleStatus_onPageHeroSkeleton", () => {
    render(<PageHeroSkeleton />);
    expect(screen.getByRole("status", { name: "Loading" })).toBeInTheDocument();
  });

  it("exposesAccessibleStatus_onPageHeaderSkeleton", () => {
    const { container } = render(<PageHeaderSkeleton />);
    expect(within(container).getByRole("status", { name: "Loading" })).toBeInTheDocument();
  });

  it("exposesAccessibleStatus_onListSkeletons", () => {
    render(
      <>
        <CardListSkeleton rows={2} />
        <NewsListSkeleton rows={2} />
        <FaqSkeleton sections={1} />
        <HomeSkeleton />
        <ProgramDetailSkeleton />
      </>,
    );

    expect(screen.getAllByRole("status", { name: "Loading" }).length).toBeGreaterThanOrEqual(4);
  });
});
