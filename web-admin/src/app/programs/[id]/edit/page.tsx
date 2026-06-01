"use client";

import { useParams, useRouter } from "next/navigation";
import { useKeycloak } from "@react-keycloak/web";
import { FormEvent, useEffect, useState } from "react";
import { listPrograms, presignUpload, attachProgramHero, publishProgram, updateProgram } from "@/lib/api";
import type { ProgramDetail } from "@/lib/types";
import {
  AdminShell,
  Alert,
  PageHeader,
  PrimaryButton,
  SecondaryButton,
  StatusBadge,
  SuccessButton,
  TextActionLink,
} from "@/components/AdminShell";
import { canManagePrograms, canPublish } from "@/lib/roles";
import { FormSkeleton, InlineSpinner } from "@/components/LoadingSkeletons";
import { FormField, inputClass, inputErrorClass } from "@/components/FormField";
import { Panel } from "@/components/ui/Panel";
import {
  hasFieldErrors,
  validateProgramUpdate,
  type FieldErrors,
} from "@/lib/validation";

export default function EditProgramPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const { keycloak } = useKeycloak();
  const [program, setProgram] = useState<ProgramDetail | null>(null);
  const [title, setTitle] = useState("");
  const [summary, setSummary] = useState("");
  const [bodyMd, setBodyMd] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [publishing, setPublishing] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});

  useEffect(() => {
    async function load() {
      if (!keycloak.token) {
        return;
      }
      try {
        setLoading(true);
        setError(null);
        const programs = await listPrograms(keycloak);
        const current = programs.find((item) => item.id === params.id);
        if (!current) {
          setError("Program not found");
          return;
        }
        setProgram(current);
        setTitle(current.title);
        setSummary(current.summary);
        setBodyMd(current.bodyMd);
      } catch (err) {
        setError(err instanceof Error ? err.message : "Failed to load program");
      } finally {
        setLoading(false);
      }
    }

    void load();
  }, [keycloak.token, params.id]);

  async function handleSave(event: FormEvent) {
    event.preventDefault();
    if (!keycloak.token || !program) {
      return;
    }

    const errors = validateProgramUpdate({ title, summary, bodyMd });
    setFieldErrors(errors);
    if (hasFieldErrors(errors)) {
      return;
    }

    try {
      setSaving(true);
      setError(null);
      setMessage(null);
      const updated = await updateProgram(keycloak, program.id, {
        title: title.trim(),
        summary: summary.trim(),
        bodyMd: bodyMd.trim(),
      });
      setProgram(updated);
      setMessage("Changes saved.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save program");
    } finally {
      setSaving(false);
    }
  }

  async function handlePublish() {
    if (!keycloak.token || !program) {
      return;
    }

    try {
      setPublishing(true);
      setError(null);
      setMessage(null);
      const updated = await publishProgram(keycloak, program.id);
      setProgram(updated);
      setMessage("Program published. Audit and email may take a few seconds.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to publish program");
    } finally {
      setPublishing(false);
    }
  }

  async function handleHeroUpload(event: React.ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (!file || !keycloak.token || !program) {
      return;
    }

    try {
      setUploading(true);
      setError(null);
      setMessage(null);
      const presign = await presignUpload(keycloak, file.name, file.type || "image/jpeg");
      const uploadResponse = await fetch(presign.uploadUrl, {
        method: "PUT",
        headers: { "Content-Type": file.type || "image/jpeg" },
        body: file,
      });
      if (!uploadResponse.ok) {
        throw new Error(
          `Failed to upload image to storage (${uploadResponse.status} ${uploadResponse.statusText})`,
        );
      }
      const updated = await attachProgramHero(keycloak, program.id, presign.assetKey);
      setProgram(updated);
      setMessage("Hero image attached.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to upload hero image");
    } finally {
      setUploading(false);
      event.target.value = "";
    }
  }

  if (loading) {
    return (
      <AdminShell>
        <PageHeader title="Edit program" />
        <FormSkeleton fields={4} />
      </AdminShell>
    );
  }

  if (error && !program) {
    return (
      <AdminShell>
        <Alert variant="error">{error}</Alert>
        <TextActionLink href="/programs" className="mt-4 inline-block">
          Back to programs
        </TextActionLink>
      </AdminShell>
    );
  }

  if (!program) {
    return null;
  }

  return (
    <AdminShell>
      <PageHeader
        title="Edit program"
        description="Update content and publish when ready."
        action={
          program.status !== "PUBLISHED" && canPublish(keycloak) ? (
            <SuccessButton onClick={() => void handlePublish()} disabled={publishing}>
              {publishing ? "Publishing…" : "Publish"}
            </SuccessButton>
          ) : program.status === "PUBLISHED" ? (
            <StatusBadge status={program.status} />
          ) : undefined
        }
      />

      <div className="mb-4 flex items-center gap-3 text-sm text-slate-600">
        <span>{program.slug}</span>
        {program.status === "PUBLISHED" && (
          <a
            href={`http://localhost:3000/programs/${program.slug}`}
            target="_blank"
            rel="noreferrer"
            className="link-action"
          >
            View public page
          </a>
        )}
      </div>

      <Panel className="max-w-2xl space-y-5" padding="md">
        <form onSubmit={(event) => void handleSave(event)} className="space-y-5" noValidate>
          {error && <Alert variant="error">{error}</Alert>}
          {message && <Alert variant="success">{message}</Alert>}
          <FormField label="Title" error={fieldErrors.title}>
            <input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className={fieldErrors.title ? inputErrorClass : inputClass}
            />
          </FormField>
          <FormField label="Summary" error={fieldErrors.summary}>
            <textarea
              rows={3}
              value={summary}
              onChange={(e) => setSummary(e.target.value)}
              className={fieldErrors.summary ? inputErrorClass : inputClass}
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
          <div className="space-y-2">
            <span className="text-sm font-medium text-slate-700">Hero image</span>
            {program.heroAssetKey && (
              <p className="text-sm text-slate-600">Current: {program.heroAssetKey}</p>
            )}
            {canManagePrograms(keycloak) && (
              <>
                <input
                  type="file"
                  accept="image/*"
                  disabled={uploading}
                  onChange={(e) => void handleHeroUpload(e)}
                  className="block w-full text-sm text-slate-600"
                />
                {uploading && <InlineSpinner label="Uploading…" />}
              </>
            )}
          </div>
          <div className="flex gap-3">
            <PrimaryButton type="submit" disabled={saving}>
              {saving ? "Saving…" : "Save changes"}
            </PrimaryButton>
            <SecondaryButton onClick={() => router.push("/programs")}>Back</SecondaryButton>
          </div>
        </form>
      </Panel>
    </AdminShell>
  );
}
