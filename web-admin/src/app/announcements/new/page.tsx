"use client";

import { useRouter } from "next/navigation";
import { useKeycloak } from "@react-keycloak/web";
import { FormEvent, useState } from "react";
import { createAnnouncement } from "@/lib/api";
import { AdminShell, Alert, PageHeader, PrimaryButton } from "@/components/AdminShell";
import { FormField, inputClass, inputErrorClass } from "@/components/FormField";
import { Panel } from "@/components/ui/Panel";
import {
  hasFieldErrors,
  validateAnnouncement,
  type FieldErrors,
} from "@/lib/validation";

export default function NewAnnouncementPage() {
  const router = useRouter();
  const { keycloak } = useKeycloak();
  const [title, setTitle] = useState("");
  const [bodyMd, setBodyMd] = useState("");
  const [pinned, setPinned] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (!keycloak.token) return;

    const errors = validateAnnouncement({ title, bodyMd });
    setFieldErrors(errors);
    if (hasFieldErrors(errors)) return;

    try {
      setSaving(true);
      setError(null);
      const created = await createAnnouncement(keycloak, {
        title: title.trim(),
        bodyMd: bodyMd.trim(),
        pinned,
      });
      router.push(`/announcements/${created.id}/edit`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create announcement");
    } finally {
      setSaving(false);
    }
  }

  return (
    <AdminShell>
      <PageHeader
        title="New announcement"
        description="Create a draft news item for the public site."
      />
      <Panel className="max-w-2xl space-y-5" padding="md">
        <form onSubmit={(e) => void handleSubmit(e)} className="space-y-5" noValidate>
          {error && <Alert variant="error">{error}</Alert>}
          <FormField label="Title" error={fieldErrors.title}>
            <input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className={fieldErrors.title ? inputErrorClass : inputClass}
            />
          </FormField>
          <FormField label="Body (Markdown)" error={fieldErrors.bodyMd}>
            <textarea
              rows={10}
              value={bodyMd}
              onChange={(e) => setBodyMd(e.target.value)}
              className={fieldErrors.bodyMd ? inputErrorClass : inputClass}
            />
          </FormField>
          <label className="flex items-center gap-2 text-sm text-slate-700">
            <input type="checkbox" checked={pinned} onChange={(e) => setPinned(e.target.checked)} />
            Pin to top of news list
          </label>
          <PrimaryButton type="submit" disabled={saving}>
            {saving ? "Creating…" : "Create draft"}
          </PrimaryButton>
        </form>
      </Panel>
    </AdminShell>
  );
}
