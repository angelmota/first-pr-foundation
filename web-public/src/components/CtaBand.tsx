import Link from "next/link";

const items = [
  {
    title: "Explore programs",
    description: "Find grants, fellowships, and partnership opportunities aligned with your mission.",
    href: "/programs",
    cta: "Our programs",
  },
  {
    title: "Read the news",
    description: "Stay current on application windows, cohort announcements, and community wins.",
    href: "/news",
    cta: "Latest updates",
  },
  {
    title: "Get answers",
    description: "Common questions about eligibility, timelines, and how we review applications.",
    href: "/faq",
    cta: "View FAQ",
  },
];

export function CtaBand() {
  return (
    <section className="bg-teal-950 text-white">
      <div className="site-shell py-14 sm:py-16">
        <ul className="grid gap-8 md:grid-cols-3">
          {items.map((item) => (
            <li
              key={item.href}
              className="flex flex-col rounded-2xl border border-white/10 bg-white/[0.04] p-7"
            >
              <h3 className="text-xl font-semibold tracking-tight">{item.title}</h3>
              <p className="mt-3 flex-1 leading-relaxed text-teal-100/85">{item.description}</p>
              <Link
                href={item.href}
                className="mt-6 inline-flex text-sm font-semibold uppercase tracking-wide text-teal-200 transition hover:text-white"
              >
                {item.cta} →
              </Link>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
