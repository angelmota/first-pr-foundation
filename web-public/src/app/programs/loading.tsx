import { CardListSkeleton, PageHeroSkeleton } from "@/components/LoadingSkeletons";

export default function Loading() {
  return (
    <>
      <PageHeroSkeleton />
      <div className="site-page">
        <CardListSkeleton rows={4} />
      </div>
    </>
  );
}
