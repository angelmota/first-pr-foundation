"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

const slides = [
  {
    eyebrow: "01 / 03",
    title: "Building Stronger",
    titleAccent: "Communities Together.",
    description:
      "We fund neighborhood-led projects in education, health, and civic engagement across the country.",
    cta: { label: "Explore programs", href: "/programs" },
  },
  {
    eyebrow: "02 / 03",
    title: "Partnerships That",
    titleAccent: "Multiply Impact.",
    description:
      "Connecting nonprofits with corporate and municipal partners for shared, lasting change.",
    cta: { label: "Learn about partnerships", href: "/programs/partnership-network" },
  },
  {
    eyebrow: "03 / 03",
    title: "Stay Informed on",
    titleAccent: "What Matters.",
    description:
      "Follow grant cycles, fellowship openings, and community milestones from the field.",
    cta: { label: "Read latest news", href: "/news" },
  },
];

export function HeroCarousel() {
  const [active, setActive] = useState(0);

  useEffect(() => {
    const timer = window.setInterval(() => {
      setActive((current) => (current + 1) % slides.length);
    }, 7000);
    return () => window.clearInterval(timer);
  }, []);

  const slide = slides[active];

  return (
    <section
      className="relative overflow-hidden bg-gradient-to-br from-teal-950 via-teal-900 to-teal-800 text-white"
      aria-roledescription="carousel"
      aria-label="Featured highlights"
    >
      <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_20%_20%,rgba(45,212,191,0.18),transparent_45%)]" />
      <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_80%_80%,rgba(16,185,129,0.12),transparent_40%)]" />

      <div className="site-shell relative py-16 sm:py-20 lg:py-24">
        <div className="grid gap-10 lg:grid-cols-[1fr_auto] lg:items-end">
          <div className="max-w-2xl">
            <p className="text-sm font-semibold uppercase tracking-[0.2em] text-teal-200/90">
              {slide.eyebrow}
            </p>
            <h1 className="mt-4 text-balance text-4xl font-semibold leading-[1.1] tracking-tight sm:text-5xl lg:text-[3.25rem]">
              {slide.title}
              <br />
              <span className="text-teal-100">{slide.titleAccent}</span>
            </h1>
            <p className="mt-5 max-w-xl text-lg leading-relaxed text-teal-50/90">
              {slide.description}
            </p>
            <Link
              href={slide.cta.href}
              className="mt-8 inline-flex items-center justify-center rounded-full bg-white px-7 py-3.5 text-sm font-semibold uppercase tracking-wide text-teal-900 shadow-lg transition hover:bg-teal-50"
            >
              {slide.cta.label}
            </Link>
          </div>

          <div className="flex flex-col items-start gap-4 lg:items-end">
            <div className="flex gap-2" role="tablist" aria-label="Choose slide">
              {slides.map((item, index) => (
                <button
                  key={item.eyebrow}
                  type="button"
                  role="tab"
                  aria-selected={index === active}
                  aria-label={`Slide ${index + 1}`}
                  onClick={() => setActive(index)}
                  className={[
                    "h-2.5 rounded-full transition-all",
                    index === active ? "w-10 bg-white" : "w-2.5 bg-white/35 hover:bg-white/55",
                  ].join(" ")}
                />
              ))}
            </div>
            <div className="hidden rounded-2xl border border-white/10 bg-white/5 p-6 backdrop-blur-sm sm:block">
              <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal-200">
                First PR Foundation
              </p>
              <p className="mt-2 max-w-xs text-sm leading-relaxed text-teal-50/80">
                Grants, partnerships, and public education for community-led impact.
              </p>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
