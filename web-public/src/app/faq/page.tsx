import { MarkdownBody } from "@/components/MarkdownBody";
import { PageHero } from "@/components/ui/PageHero";
import { Panel } from "@/components/ui/Panel";
import { fetchFaqs } from "@/lib/api";

export const dynamic = "force-dynamic";

export default async function FaqPage() {
  const faqs = await fetchFaqs();
  const categories = Array.from(new Set(faqs.map((faq) => faq.category)));

  return (
    <>
      <PageHero
        eyebrow="Support"
        title="Frequently asked questions"
        description="Eligibility, timelines, and how we review applications."
      />

      <div className="site-page space-y-8">
        {categories.map((category) => (
          <div key={category} className="space-y-4">
            <h2 className="text-sm font-semibold uppercase tracking-[0.16em] text-teal-800">
              {category}
            </h2>
            <div className="space-y-4">
              {faqs
                .filter((faq) => faq.category === category)
                .map((faq) => (
                  <Panel key={faq.id}>
                    <h3 className="text-lg font-semibold tracking-tight text-slate-900">
                      {faq.question}
                    </h3>
                    <div className="mt-4 border-t border-slate-100 pt-4">
                      <MarkdownBody content={faq.answerMd} />
                    </div>
                  </Panel>
                ))}
            </div>
          </div>
        ))}
      </div>
    </>
  );
}
