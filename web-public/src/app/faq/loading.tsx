import { FaqSkeleton, PageHeroSkeleton } from "@/components/LoadingSkeletons";

export default function Loading() {
  return (
    <>
      <PageHeroSkeleton />
      <div className="site-page">
        <FaqSkeleton sections={2} />
      </div>
    </>
  );
}
