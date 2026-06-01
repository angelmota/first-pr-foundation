import Link from "next/link";

const stats = [
  {
    value: "$2.4M+",
    headline: "in community grants awarded since 2020.",
    href: "/programs/community-grants",
    linkLabel: "View grant program",
  },
  {
    value: "120+",
    headline: "partner organizations working alongside us nationwide.",
    href: "/programs/partnership-network",
    linkLabel: "Meet our partners",
  },
  {
    value: "85%",
    headline: "of every dollar goes directly into programs on the ground.",
    href: "/faq",
    linkLabel: "How we allocate funds",
  },
];

export function ImpactStats() {
  return (
    <section className="border-y border-slate-200/80 bg-white">
      <div className="site-shell py-14 sm:py-16">
        <ul className="grid gap-10 md:grid-cols-3 md:gap-8">
          {stats.map((stat) => (
            <li key={stat.value} className="text-center md:text-left">
              <p className="text-4xl font-semibold tracking-tight text-teal-900 sm:text-5xl">
                {stat.value}
              </p>
              <p className="mt-3 text-lg leading-relaxed text-slate-600">{stat.headline}</p>
              <Link
                href={stat.href}
                className="mt-4 inline-flex text-sm font-semibold uppercase tracking-wide text-teal-800 transition hover:text-teal-950"
              >
                {stat.linkLabel} →
              </Link>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
