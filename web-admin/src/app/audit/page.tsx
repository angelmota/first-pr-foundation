"use client";

import { useKeycloak } from "@react-keycloak/web";
import { useEffect, useState } from "react";
import { listAuditEvents } from "@/lib/api";
import type { AuditEvent } from "@/lib/types";
import {
  AdminShell,
  Alert,
  DataTable,
  PageHeader,
  SecondaryButton,
} from "@/components/AdminShell";
import { TableSkeleton } from "@/components/LoadingSkeletons";

export default function AuditPage() {
  const { keycloak } = useKeycloak();
  const [events, setEvents] = useState<AuditEvent[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function load() {
      if (!keycloak.token) return;
      try {
        setLoading(true);
        setError(null);
        const result = await listAuditEvents(keycloak, page);
        setEvents(result.content);
        setTotalPages(result.totalPages);
      } catch (err) {
        setError(err instanceof Error ? err.message : "Failed to load audit events");
      } finally {
        setLoading(false);
      }
    }
    void load();
  }, [keycloak.token, page]);

  return (
    <AdminShell>
      <PageHeader
        title="Audit log"
        description="Events are written asynchronously by the worker after content changes."
      />
      {error && <Alert variant="error" className="mb-4">{error}</Alert>}
      {loading ? (
        <TableSkeleton columns={4} rows={6} />
      ) : events.length === 0 ? (
        <p className="text-slate-600">No audit events yet. Publish content to generate entries.</p>
      ) : (
        <>
          <DataTable>
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <thead className="bg-slate-50/80">
                <tr>
                  <th className="px-4 py-3 text-left font-medium text-slate-600">When</th>
                  <th className="px-4 py-3 text-left font-medium text-slate-600">Action</th>
                  <th className="px-4 py-3 text-left font-medium text-slate-600">Entity</th>
                  <th className="px-4 py-3 text-left font-medium text-slate-600">Actor</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {events.map((event) => (
                  <tr key={event.id}>
                    <td className="px-4 py-3 text-slate-600">
                      {new Date(event.occurredAt).toLocaleString()}
                    </td>
                    <td className="px-4 py-3 font-medium text-slate-900">{event.action}</td>
                    <td className="px-4 py-3 text-slate-600">
                      {event.entityType} · {event.entityId.slice(0, 8)}…
                    </td>
                    <td className="px-4 py-3 text-slate-600">{event.actorSub}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </DataTable>
          {totalPages > 1 && (
            <div className="mt-4 flex items-center gap-3">
              <SecondaryButton disabled={page === 0} onClick={() => setPage((p) => p - 1)}>
                Previous
              </SecondaryButton>
              <span className="text-sm text-slate-600">
                Page {page + 1} of {totalPages}
              </span>
              <SecondaryButton
                disabled={page >= totalPages - 1}
                onClick={() => setPage((p) => p + 1)}
              >
                Next
              </SecondaryButton>
            </div>
          )}
        </>
      )}
    </AdminShell>
  );
}
