"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { Logo } from "@/components/Logo";

const links = [
  { href: "/", label: "Home", match: (path: string) => path === "/" },
  { href: "/programs", label: "Programs", match: (path: string) => path.startsWith("/programs") },
  { href: "/news", label: "News", match: (path: string) => path.startsWith("/news") },
  { href: "/faq", label: "FAQ", match: (path: string) => path.startsWith("/faq") },
];

export function SiteHeader() {
  const pathname = usePathname();

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/95 shadow-sm backdrop-blur-md">
      <div className="site-shell flex items-center justify-between gap-4 py-3 sm:gap-6 sm:py-4">
        <Logo showTagline className="hidden sm:inline-flex" />
        <Logo showTagline={false} className="sm:hidden" />
        <div className="flex items-center gap-2 sm:gap-3">
          <nav className="hidden items-center gap-1 md:flex">
            {links.map((link) => (
              <Link
                key={link.href}
                href={link.href}
                className={link.match(pathname) ? "site-nav-link site-nav-link-active" : "site-nav-link"}
              >
                {link.label}
              </Link>
            ))}
          </nav>
          <Link href="/programs" className="site-header-cta">
            Our programs
          </Link>
        </div>
      </div>
    </header>
  );
}
