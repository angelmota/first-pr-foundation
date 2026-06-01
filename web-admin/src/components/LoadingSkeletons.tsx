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

export function AuthLoadingSkeleton({ message }: { message: string }) {
  return (
    <div className="space-y-4" role="status" aria-live="polite">
      <p className="text-sm text-slate-600">{message}</p>
      <div className="max-w-md space-y-3 rounded-2xl border border-slate-200/80 bg-white/90 p-6 shadow-sm ring-1 ring-slate-900/[0.04]">
        <SkeletonBar className="h-4 w-32" />
        <SkeletonBar className="h-8 w-56" />
        <SkeletonBar className="h-4 w-full" />
        <SkeletonBar className="h-4 w-4/5" />
      </div>
    </div>
  );
}

export function PageHeaderSkeleton() {
  return (
    <div className="mb-8 space-y-3" role="status" aria-label="Loading">
      <SkeletonBar className="h-4 w-16" />
      <div className="flex items-center justify-between gap-4">
        <SkeletonBar className="h-9 w-56" />
        <SkeletonBar className="h-10 w-32" />
      </div>
    </div>
  );
}

export function TableSkeleton({
  columns = 4,
  rows = 5,
}: {
  columns?: number;
  rows?: number;
}) {
  return (
    <div className="admin-table" role="status" aria-label="Loading">
      <div className="border-b border-slate-200 bg-slate-50/80 px-4 py-3">
        <div className="flex gap-6">
          {Array.from({ length: columns }, (_, index) => (
            <SkeletonBar key={index} className="h-4 w-20" />
          ))}
        </div>
      </div>
      <div className="divide-y divide-slate-100">
        {Array.from({ length: rows }, (_, rowIndex) => (
          <div key={rowIndex} className="flex items-center gap-6 px-4 py-4">
            {Array.from({ length: columns }, (_, colIndex) => (
              <SkeletonBar
                key={colIndex}
                className={`h-4 ${colIndex === 0 ? "w-48" : "w-20"}`}
              />
            ))}
          </div>
        ))}
      </div>
    </div>
  );
}

export function CardListSkeleton({ rows = 4 }: { rows?: number }) {
  return (
    <ul className="space-y-3" role="status" aria-label="Loading">
      {Array.from({ length: rows }, (_, index) => (
        <li
          key={index}
          className="rounded-2xl border border-slate-200/80 bg-white/90 p-5 shadow-sm ring-1 ring-slate-900/[0.04]"
        >
          <SkeletonBar className="h-5 w-3/4" />
          <SkeletonBar className="mt-2 h-4 w-40" />
        </li>
      ))}
    </ul>
  );
}

export function FormSkeleton({ fields = 4 }: { fields?: number }) {
  return (
    <div
      className="max-w-2xl space-y-5 rounded-2xl border border-slate-200/80 bg-white/90 p-6 shadow-sm ring-1 ring-slate-900/[0.04]"
      role="status"
      aria-label="Loading"
    >
      {Array.from({ length: fields }, (_, index) => (
        <div key={index} className="space-y-2">
          <SkeletonBar className="h-4 w-24" />
          <SkeletonBar className={`h-10 w-full ${index === fields - 1 ? "h-40" : ""}`} />
        </div>
      ))}
      <div className="flex gap-3 pt-2">
        <SkeletonBar className="h-10 w-28" />
        <SkeletonBar className="h-10 w-20" />
      </div>
    </div>
  );
}

export function InlineSpinner({ label }: { label: string }) {
  return (
    <span className="inline-flex items-center gap-2 text-sm text-slate-600">
      <span
        className="inline-block h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-teal-700"
        aria-hidden="true"
      />
      {label}
    </span>
  );
}
