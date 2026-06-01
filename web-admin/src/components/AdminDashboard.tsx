"use client";

import { useKeycloak } from "@react-keycloak/web";
import { useEffect } from "react";
import {
  canManageComms,
  canManagePrograms,
  canViewAudit,
} from "@/lib/roles";
import { AuthLoadingSkeleton } from "@/components/LoadingSkeletons";
import { PageHeader, PrimaryButton } from "@/components/AdminShell";
import { Panel } from "@/components/ui/Panel";

export default function AdminDashboard() {
  const { keycloak, initialized } = useKeycloak();

  useEffect(() => {
    if (initialized && !keycloak.authenticated) {
      void keycloak.login();
    }
  }, [initialized, keycloak]);

  if (!initialized) {
    return <AuthLoadingSkeleton message="Connecting to Keycloak…" />;
  }

  if (!keycloak.authenticated) {
    return <AuthLoadingSkeleton message="Redirecting to login…" />;
  }

  const token = keycloak.tokenParsed as
    | {
        email?: string;
        preferred_username?: string;
        realm_access?: { roles?: string[] };
      }
    | undefined;

  const roles = token?.realm_access?.roles ?? [];
  const displayName = token?.email ?? token?.preferred_username ?? "User";

  const quickLinks = [
    { href: "/programs", label: "Manage programs", show: canManagePrograms(keycloak) },
    { href: "/announcements", label: "Manage announcements", show: canManageComms(keycloak) },
    { href: "/audit", label: "View audit log", show: canViewAudit(keycloak) },
  ].filter((link) => link.show);

  return (
    <section className="space-y-6">
      <PageHeader
        title="Dashboard"
        description="Manage programs, announcements, and site content. Audit logs and notification emails may lag briefly after publish while background workers process events."
      />

      <Panel padding="lg">
        <dl className="grid gap-6 sm:grid-cols-2">
          <div>
            <dt className="text-xs font-semibold uppercase tracking-[0.16em] text-slate-500">
              Signed in as
            </dt>
            <dd className="mt-2 text-lg font-medium text-slate-900">{displayName}</dd>
          </div>
          <div>
            <dt className="text-xs font-semibold uppercase tracking-[0.16em] text-slate-500">
              Roles
            </dt>
            <dd className="mt-2 text-slate-900">
              {roles.length > 0 ? roles.join(", ") : "None"}
            </dd>
          </div>
        </dl>

        {quickLinks.length > 0 && (
          <div className="mt-8 flex flex-wrap gap-3 border-t border-slate-100 pt-8">
            {quickLinks.map((link) => (
              <PrimaryButton key={link.href} href={link.href}>
                {link.label}
              </PrimaryButton>
            ))}
          </div>
        )}
      </Panel>
    </section>
  );
}
