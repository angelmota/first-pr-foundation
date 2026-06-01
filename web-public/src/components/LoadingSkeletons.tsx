function SkeletonBar({
  className = "",
}: {
  className?: string;
}) {
  return (
    <div
      className={`animate-pulse rounded-md bg-slate-200 ${className}`}
      aria-hidden="true"
    />
  );
}

export function PageHeroSkeleton() {
  return (
    <div
      className="border-b border-teal-900/20 bg-gradient-to-br from-teal-950 via-teal-900 to-teal-800"
      role="status"
      aria-label="Loading"
    >
      <div className="site-shell space-y-3 py-12 sm:py-14">
        <SkeletonBar className="h-4 w-24 bg-teal-700/80" />
        <SkeletonBar className="h-10 w-72 max-w-full bg-teal-700/80" />
        <SkeletonBar className="h-5 w-full max-w-xl bg-teal-700/60" />
      </div>
    </div>
  );
}

export function PageHeaderSkeleton({
  subtitle = true,
}: {
  subtitle?: boolean;
}) {
  return (
    <div className="space-y-3" role="status" aria-label="Loading">
      <SkeletonBar className="h-4 w-24" />
      <SkeletonBar className="h-9 w-72 max-w-full" />
      {subtitle && <SkeletonBar className="h-5 w-full max-w-xl" />}
    </div>
  );
}

export function CardListSkeleton({ rows = 3 }: { rows?: number }) {
  return (
    <ul className="grid gap-4" role="status" aria-label="Loading">
      {Array.from({ length: rows }, (_, index) => (
        <li
          key={index}
          className="rounded-2xl border border-slate-200/80 bg-white/90 p-6 shadow-sm ring-1 ring-slate-900/[0.04]"
        >
          <SkeletonBar className="h-6 w-2/3" />
          <SkeletonBar className="mt-3 h-4 w-full" />
          <SkeletonBar className="mt-2 h-4 w-5/6" />
        </li>
      ))}
    </ul>
  );
}

export function NewsListSkeleton({ rows = 4 }: { rows?: number }) {
  return (
    <ul className="space-y-4" role="status" aria-label="Loading">
      {Array.from({ length: rows }, (_, index) => (
        <li
          key={index}
          className="rounded-2xl border border-slate-200/80 bg-white/90 p-6 shadow-sm ring-1 ring-slate-900/[0.04]"
        >
          <div className="flex items-start justify-between gap-4">
            <SkeletonBar className="h-6 w-3/4" />
            <SkeletonBar className="h-4 w-20 shrink-0" />
          </div>
        </li>
      ))}
    </ul>
  );
}

export function FaqSkeleton({ sections = 2 }: { sections?: number }) {
  return (
    <div className="space-y-8" role="status" aria-label="Loading">
      {Array.from({ length: sections }, (_, sectionIndex) => (
        <div key={sectionIndex} className="space-y-4">
          <SkeletonBar className="h-7 w-40" />
          <div className="space-y-4">
            {Array.from({ length: 2 }, (_, itemIndex) => (
              <div
                key={itemIndex}
                className="rounded-2xl border border-slate-200/80 bg-white/90 p-6 shadow-sm ring-1 ring-slate-900/[0.04]"
              >
                <SkeletonBar className="h-5 w-4/5" />
                <SkeletonBar className="mt-4 h-4 w-full" />
                <SkeletonBar className="mt-2 h-4 w-5/6" />
                <SkeletonBar className="mt-2 h-4 w-2/3" />
              </div>
            ))}
          </div>
        </div>
      ))}
    </div>
  );
}

export function ProgramDetailSkeleton() {
  return (
    <>
      <PageHeroSkeleton />
      <article className="site-page space-y-6" role="status" aria-label="Loading">
        <SkeletonBar className="h-4 w-28" />
        <SkeletonBar className="h-64 w-full rounded-xl" />
        <div className="rounded-2xl border border-slate-200/80 bg-white/90 p-6 shadow-sm ring-1 ring-slate-900/[0.04]">
          <SkeletonBar className="h-4 w-full" />
          <SkeletonBar className="mt-3 h-4 w-full" />
          <SkeletonBar className="mt-3 h-4 w-5/6" />
          <SkeletonBar className="mt-3 h-4 w-2/3" />
        </div>
      </article>
    </>
  );
}

export function HomeSkeleton() {
  return (
    <div role="status" aria-label="Loading">
      <div className="bg-gradient-to-br from-teal-950 via-teal-900 to-teal-800 py-16 sm:py-24">
        <div className="site-shell space-y-4">
          <SkeletonBar className="h-4 w-16 bg-teal-700/80" />
          <SkeletonBar className="h-12 w-full max-w-xl bg-teal-700/80" />
          <SkeletonBar className="h-12 w-full max-w-lg bg-teal-700/80" />
          <SkeletonBar className="mt-4 h-5 w-full max-w-md bg-teal-700/60" />
          <SkeletonBar className="mt-8 h-11 w-40 rounded-full bg-white/30" />
        </div>
      </div>
      <div className="site-shell py-14">
        <div className="grid gap-8 md:grid-cols-3">
          {Array.from({ length: 3 }, (_, index) => (
            <div key={index} className="space-y-3">
              <SkeletonBar className="h-10 w-24" />
              <SkeletonBar className="h-5 w-full" />
              <SkeletonBar className="h-4 w-32" />
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export function BannerSkeleton() {
  return (
    <div
      className="border-b border-amber-200/80 bg-amber-50/90 backdrop-blur-sm"
      role="status"
      aria-label="Loading site banner"
    >
      <div className="site-shell py-3">
        <SkeletonBar className="h-4 w-full max-w-3xl bg-amber-200/80" />
      </div>
    </div>
  );
}
