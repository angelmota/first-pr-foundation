"use client";

import { useRouter } from "next/navigation";
import { useKeycloak } from "@react-keycloak/web";
import { FormEvent, useState } from "react";
import { createProgram } from "@/lib/api";
import { AdminShell, Alert, PageHeader, PrimaryButton } from "@/components/AdminShell";
import { FormField, inputClass, inputErrorClass } from "@/components/FormField";
import { Panel } from "@/components/ui/Panel";
import {
  hasFieldErrors,
  validateProgramCreate,
  type FieldErrors,
} from "@/lib/validation";

export default function NewProgramPage() {
  const router = useRouter();
  const { keycloak } = useKeycloak();
  const [slug, setSlug] = useState("");
  const [title, setTitle] = useState("");
  const [summary, setSummary] = useState("");
  const [bodyMd, setBodyMd] = useState("");
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (!keycloak.token) {
      return;
    }

    const errors = validateProgramCreate({ slug, title, summary, bodyMd });
    setFieldErrors(errors);
    if (hasFieldErrors(errors)) {
      return;
    }

    try {
      setSaving(true);
      setError(null);
      const program = await createProgram(keycloak, {
        slug: slug.trim(),
        title: title.trim(),
        summary: summary.trim(),
        bodyMd: bodyMd.trim(),
      });
      router.push(`/programs/${program.id}/edit`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create program");
    } finally {
      setSaving(false);
    }
  }

  return (
    <AdminShell>
      <PageHeader
        title="New program"
        description="Create a draft program page for the public site."
      />
      <Panel className="max-w-2xl space-y-5" padding="md">
        <form onSubmit={(event) => void handleSubmit(event)} className="space-y-5" noValidate>
          {error && <Alert variant="error">{error}</Alert>}
          <FormField label="Slug" hint="lowercase-kebab-case" error={fieldErrors.slug}>
            <input
              value={slug}
              onChange={(e) => setSlug(e.target.value)}
              className={fieldErrors.slug ? inputErrorClass : inputClass}
            />
          </FormField>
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
              rows={8}
              value={bodyMd}
              onChange={(e) => setBodyMd(e.target.value)}
              className={fieldErrors.bodyMd ? inputErrorClass : inputClass}
            />
          </FormField>
          <PrimaryButton type="submit" disabled={saving}>
            {saving ? "Saving…" : "Create draft"}
          </PrimaryButton>
        </form>
      </Panel>
    </AdminShell>
  );
}
