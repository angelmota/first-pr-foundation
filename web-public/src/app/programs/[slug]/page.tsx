import { MarkdownBody } from "@/components/MarkdownBody";
import { PageHero } from "@/components/ui/PageHero";
import { Panel } from "@/components/ui/Panel";
import { TextLink } from "@/components/ui/ButtonLink";
import { fetchPublishedProgram, heroImageUrl } from "@/lib/api";
import { notFound } from "next/navigation";

export const dynamic = "force-dynamic";

export default async function ProgramDetailPage({
  params,
}: {
  params: { slug: string };
}) {
  const program = await fetchPublishedProgram(params.slug);
  if (!program) {
    notFound();
  }

  const heroUrl = heroImageUrl(program.heroAssetKey);

  return (
    <>
      <PageHero title={program.title} description={program.summary} />

      <article className="site-page space-y-8">
        <TextLink href="/programs">← All programs</TextLink>

        {heroUrl && (
          <Panel padding="sm" className="overflow-hidden p-2 sm:p-2">
            {/* eslint-disable-next-line @next/next/no-img-element */}
            <img
              src={heroUrl}
              alt=""
              className="h-64 w-full rounded-[1rem] object-cover sm:h-80"
            />
          </Panel>
        )}

        <Panel>
          <MarkdownBody content={program.bodyMd} />
        </Panel>
      </article>
    </>
  );
}
