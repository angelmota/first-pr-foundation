"use client";

import { useKeycloak } from "@react-keycloak/web";
import { FormEvent, useEffect, useState } from "react";
import { createBanner, listBanners, updateBanner } from "@/lib/api";
import type { Banner } from "@/lib/types";
import {
  AdminShell,
  Alert,
  PageHeader,
  PrimaryButton,
  SecondaryButton,
  TextActionLink,
} from "@/components/AdminShell";
import { CardListSkeleton } from "@/components/LoadingSkeletons";
import { FormField, inputClass, inputErrorClass } from "@/components/FormField";
import { Panel } from "@/components/ui/Panel";
import {
  hasFieldErrors,
  validateBanner,
  type FieldErrors,
} from "@/lib/validation";

function toLocalInput(iso: string): string {
  return iso.slice(0, 16);
}

export default function BannersPage() {
  const { keycloak } = useKeycloak();
  const [banners, setBanners] = useState<Banner[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [message, setMessage] = useState("");
  const [active, setActive] = useState(true);
  const [startsAt, setStartsAt] = useState("2026-01-01T00:00");
  const [endsAt, setEndsAt] = useState("2026-12-31T23:59");
  const [saving, setSaving] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});

  async function reload() {
    if (!keycloak.token) return;
    setBanners(await listBanners(keycloak));
  }

  useEffect(() => {
    async function load() {
      if (!keycloak.token) return;
      try {
        setLoading(true);
        await reload();
      } catch (err) {
        setError(err instanceof Error ? err.message : "Failed to load banners");
      } finally {
        setLoading(false);
      }
    }
    void load();
  }, [keycloak.token]);

  function startEdit(banner: Banner) {
    setEditingId(banner.id);
    setMessage(banner.message);
    setActive(banner.active);
    setStartsAt(toLocalInput(banner.startsAt));
    setEndsAt(toLocalInput(banner.endsAt));
    setShowForm(true);
  }

  function resetForm() {
    setEditingId(null);
    setMessage("");
    setActive(true);
    setStartsAt("2026-01-01T00:00");
    setEndsAt("2026-12-31T23:59");
    setShowForm(false);
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (!keycloak.token) return;

    const errors = validateBanner({ message, startsAt, endsAt });
    setFieldErrors(errors);
    if (hasFieldErrors(errors)) return;

    const payload = {
      message,
      active,
      startsAt: new Date(startsAt).toISOString(),
      endsAt: new Date(endsAt).toISOString(),
    };
    try {
      setSaving(true);
      setError(null);
      if (editingId) {
        await updateBanner(keycloak, editingId, payload);
      } else {
        await createBanner(keycloak, payload);
      }
      resetForm();
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save banner");
    } finally {
      setSaving(false);
    }
  }

  return (
    <AdminShell>
      <PageHeader
        title="Banners"
        description="Site-wide alert banners shown at the top of the public site."
        action={
          <PrimaryButton onClick={() => setShowForm(true)}>New banner</PrimaryButton>
        }
      />
      {error && <Alert variant="error" className="mb-4">{error}</Alert>}

      {showForm && (
        <Panel className="mb-8 max-w-2xl space-y-4" padding="md">
          <h2 className="text-lg font-semibold text-slate-900">
            {editingId ? "Edit banner" : "New banner"}
          </h2>
          <form onSubmit={(e) => void handleSubmit(e)} className="space-y-4" noValidate>
            <FormField label="Message" error={fieldErrors.message}>
              <textarea
                rows={2}
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                className={fieldErrors.message ? inputErrorClass : inputClass}
              />
            </FormField>
            <label className="flex items-center gap-2 text-sm text-slate-700">
              <input type="checkbox" checked={active} onChange={(e) => setActive(e.target.checked)} />
              Active
            </label>
            <div className="grid gap-3 sm:grid-cols-2">
              <FormField label="Starts" error={fieldErrors.startsAt}>
                <input
                  type="datetime-local"
                  value={startsAt}
                  onChange={(e) => setStartsAt(e.target.value)}
                  className={fieldErrors.startsAt ? inputErrorClass : inputClass}
                />
              </FormField>
              <FormField label="Ends" error={fieldErrors.endsAt}>
                <input
                  type="datetime-local"
                  value={endsAt}
                  onChange={(e) => setEndsAt(e.target.value)}
                  className={fieldErrors.endsAt ? inputErrorClass : inputClass}
                />
              </FormField>
            </div>
            <div className="flex gap-3">
              <PrimaryButton type="submit" disabled={saving}>
                {saving ? "Saving…" : "Save"}
              </PrimaryButton>
              <SecondaryButton onClick={resetForm}>Cancel</SecondaryButton>
            </div>
          </form>
        </Panel>
      )}

      {loading ? (
        <CardListSkeleton rows={3} />
      ) : (
        <ul className="space-y-3">
          {banners.map((banner) => (
            <li key={banner.id}>
              <Panel padding="sm">
                <div className="flex items-start justify-between gap-4">
                  <div>
                    <p className="font-medium text-slate-900">{banner.message}</p>
                    <p className="text-sm text-slate-500">
                      {banner.active ? "Active" : "Inactive"} ·{" "}
                      {new Date(banner.startsAt).toLocaleDateString()} –{" "}
                      {new Date(banner.endsAt).toLocaleDateString()}
                    </p>
                  </div>
                  <TextActionLink onClick={() => startEdit(banner)}>Edit</TextActionLink>
                </div>
              </Panel>
            </li>
          ))}
        </ul>
      )}
    </AdminShell>
  );
}
