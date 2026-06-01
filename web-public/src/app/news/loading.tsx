import { NewsListSkeleton, PageHeroSkeleton } from "@/components/LoadingSkeletons";

export default function Loading() {
  return (
    <>
      <PageHeroSkeleton />
      <div className="site-page">
        <NewsListSkeleton rows={4} />
      </div>
    </>
  );
}
