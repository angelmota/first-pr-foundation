import Link from "next/link";
import { Logo } from "@/components/Logo";
import { fetchPublishedAnnouncements } from "@/lib/api";

const quickLinks = [
  { href: "/programs", label: "Programs" },
  { href: "/news", label: "News" },
  { href: "/faq", label: "FAQ" },
];

export async function SiteFooter() {
  const announcements = await fetchPublishedAnnouncements().catch(() => []);
  const recent = announcements.slice(0, 3);

  return (
    <footer className="border-t border-slate-200 bg-slate-100">
      <div className="site-shell py-12 sm:py-14">
        <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-4">
          <div>
            <h2 className="text-sm font-semibold uppercase tracking-[0.16em] text-teal-900">
              General contact
            </h2>
            <address className="mt-4 space-y-2 not-italic text-sm leading-relaxed text-slate-600">
              <p>000 NotExist Avenue, Suite 400</p>
              <p>Carame, CA 90210</p>
              <p>
                <a className="text-teal-800 hover:text-teal-950" href="mailto:info@fpr.demo">
                  info@fpr.demo
                </a>
              </p>
              <p>
                <a className="text-teal-800 hover:text-teal-950" href="tel:+15555555555">
                  (555) 555-5555
                </a>
              </p>
            </address>
          </div>

          <div>
            <h2 className="text-sm font-semibold uppercase tracking-[0.16em] text-teal-900">
              Quick links
            </h2>
            <ul className="mt-4 space-y-2">
              {quickLinks.map((link) => (
                <li key={link.href}>
                  <Link
                    href={link.href}
                    className="text-sm text-slate-600 transition hover:text-teal-900"
                  >
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>

          <div className="sm:col-span-2 lg:col-span-1">
            <h2 className="text-sm font-semibold uppercase tracking-[0.16em] text-teal-900">
              Recent news
            </h2>
            {recent.length === 0 ? (
              <p className="mt-4 text-sm text-slate-600">No announcements yet.</p>
            ) : (
              <ul className="mt-4 space-y-3">
                {recent.map((item) => (
                  <li key={item.id}>
                    <Link
                      href="/news"
                      className="text-sm leading-snug text-slate-600 transition hover:text-teal-900"
                    >
                      {item.title}
                    </Link>
                  </li>
                ))}
              </ul>
            )}
          </div>

          <div className="sm:col-span-2 lg:col-span-1">
            <Logo href="/" variant="full" showTagline className="origin-left" />
            <p className="mt-4 max-w-sm text-sm leading-relaxed text-slate-500">
              Fictional nonprofit demo — all content is synthetic for portfolio and learning
              purposes.
            </p>
          </div>
        </div>

        <div className="mt-10 border-t border-slate-200 pt-6 text-sm text-slate-500">
          © {new Date().getFullYear()} First PR Foundation. All rights reserved.
        </div>
      </div>
    </footer>
  );
}
