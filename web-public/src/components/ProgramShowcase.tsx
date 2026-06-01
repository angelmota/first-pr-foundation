import Link from "next/link";
import { MergeGlyphMark } from "@/components/Logo";
import type { ProgramSummary } from "@/lib/types";

type ProgramShowcaseProps = {
  programs: ProgramSummary[];
};

export function ProgramShowcase({ programs }: ProgramShowcaseProps) {
  const featured = programs.slice(0, 4);

  return (
    <section className="bg-slate-50/80">
      <div className="site-shell py-14 sm:py-16">
        <div className="mx-auto max-w-3xl text-center">
          <p className="text-sm font-semibold uppercase tracking-[0.2em] text-teal-800">
            Our programs
          </p>
          <h2 className="mt-3 text-balance text-3xl font-semibold tracking-tight text-slate-900 sm:text-4xl">
            Support that meets communities where they are
          </h2>
          <p className="mt-4 text-lg leading-relaxed text-slate-600">
            From classroom fellowships to rural health grants, our initiatives help local leaders
            deliver lasting results.
          </p>
        </div>

        <ul className="mt-12 grid gap-6 sm:grid-cols-2">
          {featured.map((program) => (
            <li key={program.id}>
              <Link href={`/programs/${program.slug}`} className="group block h-full">
                <article className="flex h-full flex-col rounded-2xl border border-slate-200/80 bg-white p-7 shadow-sm ring-1 ring-slate-900/[0.04] transition duration-200 hover:-translate-y-0.5 hover:border-teal-200 hover:shadow-md">
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-br from-teal-700 to-emerald-500 text-white shadow-sm">
                    <MergeGlyphMark className="h-6 w-6" />
                  </div>
                  <h3 className="mt-5 text-xl font-semibold tracking-tight text-slate-900 group-hover:text-teal-900">
                    {program.title}
                  </h3>
                  <p className="mt-3 flex-1 leading-relaxed text-slate-600">{program.summary}</p>
                  <p className="mt-5 text-sm font-semibold uppercase tracking-wide text-teal-800">
                    Learn more →
                  </p>
                </article>
              </Link>
            </li>
          ))}
        </ul>

        {programs.length > 4 && (
          <div className="mt-10 text-center">
            <Link
              href="/programs"
              className="inline-flex rounded-full border border-teal-800 px-6 py-3 text-sm font-semibold uppercase tracking-wide text-teal-900 transition hover:bg-teal-800 hover:text-white"
            >
              View all programs
            </Link>
          </div>
        )}
      </div>
    </section>
  );
}
