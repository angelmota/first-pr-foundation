import Link from "next/link";
import type { AnnouncementSummary } from "@/lib/types";

type NewsHighlightProps = {
  announcements: AnnouncementSummary[];
};

export function NewsHighlight({ announcements }: NewsHighlightProps) {
  const latest = announcements.slice(0, 3);

  if (latest.length === 0) {
    return null;
  }

  return (
    <section className="bg-white">
      <div className="site-shell py-14 sm:py-16">
        <div className="grid gap-10 lg:grid-cols-[minmax(0,1fr)_minmax(0,1.2fr)] lg:items-start">
          <div>
            <p className="text-sm font-semibold uppercase tracking-[0.2em] text-teal-800">
              Recent news
            </p>
            <h2 className="mt-3 text-3xl font-semibold tracking-tight text-slate-900 sm:text-4xl">
              Updates from the field
            </h2>
            <p className="mt-4 leading-relaxed text-slate-600">
              Grant cycles, fellowship openings, and milestones from programs we support across the
              country.
            </p>
            <Link
              href="/news"
              className="mt-6 inline-flex rounded-full bg-teal-800 px-6 py-3 text-sm font-semibold uppercase tracking-wide text-white transition hover:bg-teal-700"
            >
              View all news
            </Link>
          </div>

          <ul className="divide-y divide-slate-200 rounded-2xl border border-slate-200/80 bg-slate-50/50">
            {latest.map((item) => (
              <li key={item.id} className="px-6 py-5 first:rounded-t-2xl last:rounded-b-2xl">
                <div className="flex flex-wrap items-center gap-2">
                  {item.pinned && (
                    <span className="inline-flex rounded-full bg-teal-100 px-2.5 py-0.5 text-xs font-semibold uppercase tracking-wide text-teal-900">
                      Pinned
                    </span>
                  )}
                  {item.publishedAt && (
                    <time className="text-xs font-medium uppercase tracking-wide text-slate-500">
                      {new Date(item.publishedAt).toLocaleDateString(undefined, {
                        month: "short",
                        day: "numeric",
                        year: "numeric",
                      })}
                    </time>
                  )}
                </div>
                <p className="mt-2 text-lg font-medium leading-snug text-slate-900">{item.title}</p>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  );
}
