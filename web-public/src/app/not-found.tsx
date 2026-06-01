import { ButtonLink } from "@/components/ui/ButtonLink";
import { PageHero } from "@/components/ui/PageHero";
import { Panel } from "@/components/ui/Panel";

export default function NotFound() {
  return (
    <>
      <PageHero title="Page not found" description="The page you requested does not exist or may have moved." />
      <div className="site-page">
        <Panel padding="lg" className="mx-auto max-w-lg text-center">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-teal-700">404</p>
          <p className="mt-3 text-slate-600">
            Try returning home or browsing our programs and news.
          </p>
          <div className="mt-8">
            <ButtonLink href="/">Back to home</ButtonLink>
          </div>
        </Panel>
      </div>
    </>
  );
}
