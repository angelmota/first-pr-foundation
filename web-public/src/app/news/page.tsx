import { PageHero } from "@/components/ui/PageHero";
import { Panel } from "@/components/ui/Panel";
import { fetchPublishedAnnouncements } from "@/lib/api";

export const dynamic = "force-dynamic";

export default async function NewsPage() {
  const announcements = await fetchPublishedAnnouncements();

  return (
    <>
      <PageHero
        eyebrow="Updates"
        title="News"
        description="Updates from First PR Foundation programs and partnerships."
      />

      <div className="site-page">
        {announcements.length === 0 ? (
          <Panel>
            <p className="text-slate-600">No announcements yet.</p>
          </Panel>
        ) : (
          <ul className="space-y-5">
            {announcements.map((item) => (
              <li key={item.id}>
                <Panel>
                  <div className="flex items-start justify-between gap-4">
                    <h2 className="text-xl font-semibold tracking-tight text-slate-900">
                      {item.pinned && (
                        <span className="mr-2 inline-flex rounded-full bg-teal-50 px-2.5 py-0.5 text-xs font-semibold uppercase tracking-wide text-teal-800 ring-1 ring-teal-100">
                          Pinned
                        </span>
                      )}
                      {item.title}
                    </h2>
                    {item.publishedAt && (
                      <time className="shrink-0 text-sm text-slate-500">
                        {new Date(item.publishedAt).toLocaleDateString()}
                      </time>
                    )}
                  </div>
                </Panel>
              </li>
            ))}
          </ul>
        )}
      </div>
    </>
  );
}
