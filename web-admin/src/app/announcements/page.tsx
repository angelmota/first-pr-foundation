"use client";

import { useKeycloak } from "@react-keycloak/web";
import { useEffect, useState } from "react";
import { listAnnouncements } from "@/lib/api";
import type { AnnouncementDetail } from "@/lib/types";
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

export default function AnnouncementsPage() {
  const { keycloak } = useKeycloak();
  const [items, setItems] = useState<AnnouncementDetail[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function load() {
      if (!keycloak.token) return;
      try {
        setLoading(true);
        setError(null);
        setItems(await listAnnouncements(keycloak));
      } catch (err) {
        setError(err instanceof Error ? err.message : "Failed to load announcements");
      } finally {
        setLoading(false);
      }
    }
    void load();
  }, [keycloak.token]);

  return (
    <AdminShell>
      <PageHeader
        title="Announcements"
        description="Draft and publish news items for the public site."
        action={<PrimaryButton href="/announcements/new">New announcement</PrimaryButton>}
      />
      {loading && <TableSkeleton columns={4} rows={4} />}
      {error && <Alert variant="error">{error}</Alert>}
      {!loading && !error && items.length === 0 && (
        <p className="text-slate-600">No announcements yet.</p>
      )}
      {!loading && !error && items.length > 0 && (
        <DataTable>
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50/80">
              <tr>
                <th className="px-4 py-3 text-left font-medium text-slate-600">Title</th>
                <th className="px-4 py-3 text-left font-medium text-slate-600">Status</th>
                <th className="px-4 py-3 text-left font-medium text-slate-600">Pinned</th>
                <th className="px-4 py-3 text-right font-medium text-slate-600">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {items.map((item) => (
                <tr key={item.id}>
                  <td className="px-4 py-3 font-medium text-slate-900">{item.title}</td>
                  <td className="px-4 py-3">
                    <StatusBadge status={item.status} />
                  </td>
                  <td className="px-4 py-3 text-slate-600">{item.pinned ? "Yes" : "No"}</td>
                  <td className="px-4 py-3 text-right">
                    <TextActionLink href={`/announcements/${item.id}/edit`}>Edit</TextActionLink>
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
