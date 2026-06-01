"use client";

import Link from "next/link";
import { useKeycloak } from "@react-keycloak/web";
import { usePathname } from "next/navigation";
import {
  canManageComms,
  canManagePrograms,
  canViewAudit,
} from "@/lib/roles";

const allLinks = [
  { href: "/", label: "Dashboard", match: (path: string) => path === "/" },
  { href: "/programs", label: "Programs", match: (path: string) => path.startsWith("/programs"), visible: canManagePrograms },
  { href: "/announcements", label: "Announcements", match: (path: string) => path.startsWith("/announcements"), visible: canManageComms },
  { href: "/faqs", label: "FAQs", match: (path: string) => path.startsWith("/faqs"), visible: canManageComms },
  { href: "/banners", label: "Banners", match: (path: string) => path.startsWith("/banners"), visible: canManageComms },
  { href: "/audit", label: "Audit", match: (path: string) => path.startsWith("/audit"), visible: canViewAudit },
];

export function AdminNav() {
  const { keycloak, initialized } = useKeycloak();
  const pathname = usePathname();

  if (!initialized || !keycloak.authenticated) {
    return null;
  }

  const links = allLinks.filter((link) => !link.visible || link.visible(keycloak));

  return (
    <nav className="flex flex-wrap items-center justify-end gap-1 sm:gap-2">
      {links.map((link) => (
        <Link
          key={link.href}
          href={link.href}
          className={
            link.match(pathname) ? "admin-nav-link admin-nav-link-active" : "admin-nav-link"
          }
        >
          {link.label}
        </Link>
      ))}
      <button
        type="button"
        onClick={() => void keycloak.logout()}
        className="admin-nav-link text-slate-500"
      >
        Sign out
      </button>
    </nav>
  );
}
