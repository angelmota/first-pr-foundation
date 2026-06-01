"use client";

import { useParams } from "next/navigation";
import { useKeycloak } from "@react-keycloak/web";
import { FormEvent, useEffect, useState } from "react";
import { listAnnouncements, publishAnnouncement, updateAnnouncement } from "@/lib/api";
import type { AnnouncementDetail } from "@/lib/types";
import {
  AdminShell,
  Alert,
  PageHeader,
  PrimaryButton,
  StatusBadge,
  SuccessButton,
  TextActionLink,
} from "@/components/AdminShell";
import { canPublish } from "@/lib/roles";
import { FormSkeleton } from "@/components/LoadingSkeletons";
import { FormField, inputClass, inputErrorClass } from "@/components/FormField";
import { Panel } from "@/components/ui/Panel";
import {
  hasFieldErrors,
  validateAnnouncement,
  type FieldErrors,
} from "@/lib/validation";

export default function EditAnnouncementPage() {
  const params = useParams<{ id: string }>();
  const { keycloak } = useKeycloak();
  const [item, setItem] = useState<AnnouncementDetail | null>(null);
  const [title, setTitle] = useState("");
  const [bodyMd, setBodyMd] = useState("");
  const [pinned, setPinned] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [publishing, setPublishing] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});

  useEffect(() => {
    async function load() {
      if (!keycloak.token) return;
      try {
        setLoading(true);
        const current = (await listAnnouncements(keycloak)).find((a) => a.id === params.id);
        if (!current) {
          setError("Announcement not found");
          return;
        }
        setItem(current);
        setTitle(current.title);
        setBodyMd(current.bodyMd);
        setPinned(current.pinned);
      } catch (err) {
        setError(err instanceof Error ? err.message : "Failed to load");
      } finally {
        setLoading(false);
      }
    }
    void load();
  }, [keycloak.token, params.id]);

  async function handleSave(event: FormEvent) {
    event.preventDefault();
    if (!keycloak.token || !item) return;

    const errors = validateAnnouncement({ title, bodyMd });
    setFieldErrors(errors);
    if (hasFieldErrors(errors)) return;

    try {
      setSaving(true);
      setError(null);
      setMessage(null);
      setItem(
        await updateAnnouncement(keycloak, item.id, {
          title: title.trim(),
          bodyMd: bodyMd.trim(),
          pinned,
        }),
      );
      setMessage("Changes saved.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save");
    } finally {
      setSaving(false);
    }
  }

  async function handlePublish() {
    if (!keycloak.token || !item) return;
    try {
      setPublishing(true);
      setError(null);
      setMessage(null);
      setItem(await publishAnnouncement(keycloak, item.id));
      setMessage("Published. Audit and email may take a few seconds.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to publish");
    } finally {
      setPublishing(false);
    }
  }

  if (loading) {
    return (
      <AdminShell>
        <PageHeader title="Edit announcement" />
        <FormSkeleton fields={3} />
      </AdminShell>
    );
  }

  if (!item) {
    return (
      <AdminShell>
        <Alert variant="error">{error ?? "Not found"}</Alert>
        <TextActionLink href="/announcements" className="mt-4 inline-block">
          Back
        </TextActionLink>
      </AdminShell>
    );
  }

  return (
    <AdminShell>
      <PageHeader
        title="Edit announcement"
        description="Update content and publish when ready."
        action={
          item.status !== "PUBLISHED" && canPublish(keycloak) ? (
            <SuccessButton onClick={() => void handlePublish()} disabled={publishing}>
              {publishing ? "Publishing…" : "Publish"}
            </SuccessButton>
          ) : item.status === "PUBLISHED" ? (
            <StatusBadge status={item.status} />
          ) : undefined
        }
      />
      <Panel className="max-w-2xl space-y-5" padding="md">
        <form onSubmit={(e) => void handleSave(e)} className="space-y-5" noValidate>
          {error && <Alert variant="error">{error}</Alert>}
          {message && <Alert variant="success">{message}</Alert>}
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
            {saving ? "Saving…" : "Save changes"}
          </PrimaryButton>
        </form>
      </Panel>
    </AdminShell>
  );
}
