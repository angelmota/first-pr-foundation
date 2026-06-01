import Link from "next/link";
import { PageHero } from "@/components/ui/PageHero";
import { Panel } from "@/components/ui/Panel";
import { fetchPublishedPrograms } from "@/lib/api";

export const dynamic = "force-dynamic";

export default async function ProgramsPage() {
  const programs = await fetchPublishedPrograms();

  return (
    <>
      <PageHero
        eyebrow="Our programs"
        title="Community programs"
        description="Grants, partnerships, and education initiatives supported by First PR Foundation."
      />

      <div className="site-page">
        {programs.length === 0 ? (
          <Panel>
            <p className="text-slate-600">No published programs yet.</p>
          </Panel>
        ) : (
          <ul className="grid gap-6 sm:grid-cols-2">
            {programs.map((program) => (
              <li key={program.id}>
                <Link href={`/programs/${program.slug}`} className="block h-full">
                  <Panel hover padding="md" className="h-full">
                    <h2 className="text-xl font-semibold tracking-tight text-slate-900">
                      {program.title}
                    </h2>
                    <p className="mt-3 leading-relaxed text-slate-600">{program.summary}</p>
                    <p className="mt-4 text-sm font-semibold uppercase tracking-wide text-teal-800">
                      Read program →
                    </p>
                  </Panel>
                </Link>
              </li>
            ))}
          </ul>
        )}
      </div>
    </>
  );
}
