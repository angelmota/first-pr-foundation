type PageHeroProps = {
  eyebrow?: string;
  title: string;
  description?: string;
};

export function PageHero({ eyebrow, title, description }: PageHeroProps) {
  return (
    <section className="border-b border-teal-900/20 bg-gradient-to-br from-teal-950 via-teal-900 to-teal-800 text-white">
      <div className="site-shell py-12 sm:py-14">
        {eyebrow && (
          <p className="text-sm font-semibold uppercase tracking-[0.2em] text-teal-200/90">
            {eyebrow}
          </p>
        )}
        <h1 className="mt-3 text-balance text-3xl font-semibold tracking-tight sm:text-4xl">
          {title}
        </h1>
        {description && (
          <p className="mt-4 max-w-2xl text-lg leading-relaxed text-teal-50/90">{description}</p>
        )}
      </div>
    </section>
  );
}
