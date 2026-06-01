"use client";

import { useKeycloak } from "@react-keycloak/web";
import { useEffect, useState } from "react";
import { listPrograms } from "@/lib/api";
import type { ProgramDetail } from "@/lib/types";
import { canManagePrograms } from "@/lib/roles";
import {
  AdminShell,
  Alert,
  DataTable,
  PageHeader,
  PrimaryButton,
  StatusBadge,
  TextActionLink,
} from "@/components/AdminShell";
import { TableSkeleton } from "@/components/LoadingSkeletons";

export default function ProgramsPage() {
  const { keycloak } = useKeycloak();
  const [programs, setPrograms] = useState<ProgramDetail[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function load() {
      if (!keycloak.token) {
        return;
      }
      try {
        setLoading(true);
        setError(null);
        setPrograms(await listPrograms(keycloak));
      } catch (err) {
        setError(err instanceof Error ? err.message : "Failed to load programs");
      } finally {
        setLoading(false);
      }
    }

    void load();
  }, [keycloak.token]);

  return (
    <AdminShell>
      <PageHeader
        title="Programs"
        description="Create, edit, and publish program pages for the public site."
        action={
          canManagePrograms(keycloak) ? (
            <PrimaryButton href="/programs/new">New program</PrimaryButton>
          ) : undefined
        }
      />

      {loading && <TableSkeleton columns={4} rows={5} />}
      {error && <Alert variant="error">{error}</Alert>}

      {!loading && !error && programs.length === 0 && (
        <p className="text-slate-600">No programs yet. Create your first draft.</p>
      )}

      {!loading && !error && programs.length > 0 && (
        <DataTable>
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50/80">
              <tr>
                <th className="px-4 py-3 text-left font-medium text-slate-600">Title</th>
                <th className="px-4 py-3 text-left font-medium text-slate-600">Slug</th>
                <th className="px-4 py-3 text-left font-medium text-slate-600">Status</th>
                <th className="px-4 py-3 text-right font-medium text-slate-600">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {programs.map((program) => (
                <tr key={program.id}>
                  <td className="px-4 py-3 font-medium text-slate-900">{program.title}</td>
                  <td className="px-4 py-3 text-slate-600">{program.slug}</td>
                  <td className="px-4 py-3">
                    <StatusBadge status={program.status} />
                  </td>
                  <td className="px-4 py-3 text-right">
                    <TextActionLink href={`/programs/${program.id}/edit`}>Edit</TextActionLink>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </DataTable>
      )}
    </AdminShell>
  );
}
