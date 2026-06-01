"use client";

import { useKeycloak } from "@react-keycloak/web";
import { FormEvent, useEffect, useState } from "react";
import { createFaq, deleteFaq, listFaqs } from "@/lib/api";
import type { Faq } from "@/lib/types";
import { canDeleteFaq } from "@/lib/roles";
import {
  AdminShell,
  Alert,
  PageHeader,
  PrimaryButton,
} from "@/components/AdminShell";
import { CardListSkeleton } from "@/components/LoadingSkeletons";
import { FormField, inputClass, inputErrorClass } from "@/components/FormField";
import { Panel } from "@/components/ui/Panel";
import {
  hasFieldErrors,
  validateFaq,
  type FieldErrors,
} from "@/lib/validation";

export default function FaqsPage() {
  const { keycloak } = useKeycloak();
  const [faqs, setFaqs] = useState<Faq[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [question, setQuestion] = useState("");
  const [answerMd, setAnswerMd] = useState("");
  const [category, setCategory] = useState("General");
  const [sortOrder, setSortOrder] = useState(1);
  const [saving, setSaving] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});

  async function reload() {
    if (!keycloak.token) return;
    setFaqs(await listFaqs(keycloak));
  }

  useEffect(() => {
    async function load() {
      if (!keycloak.token) return;
      try {
        setLoading(true);
        await reload();
      } catch (err) {
        setError(err instanceof Error ? err.message : "Failed to load FAQs");
      } finally {
        setLoading(false);
      }
    }
    void load();
  }, [keycloak.token]);

  async function handleCreate(event: FormEvent) {
    event.preventDefault();
    if (!keycloak.token) return;

    const errors = validateFaq({ question, answerMd, category, sortOrder });
    setFieldErrors(errors);
    if (hasFieldErrors(errors)) return;

    try {
      setSaving(true);
      setError(null);
      await createFaq(keycloak, {
        question: question.trim(),
        answerMd: answerMd.trim(),
        category: category.trim(),
        sortOrder,
      });
      setQuestion("");
      setAnswerMd("");
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create FAQ");
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(id: string) {
    if (!keycloak.token) return;
    await deleteFaq(keycloak, id);
    await reload();
  }

  return (
    <AdminShell>
      <PageHeader
        title="FAQs"
        description="Manage frequently asked questions shown on the public FAQ page."
      />
      {error && <Alert variant="error" className="mb-4">{error}</Alert>}

      <Panel className="mb-8 max-w-2xl space-y-4" padding="md">
        <h2 className="text-lg font-semibold text-slate-900">Add FAQ</h2>
        <form onSubmit={(e) => void handleCreate(e)} className="space-y-4" noValidate>
          <FormField label="Question" error={fieldErrors.question}>
            <input
              placeholder="Question"
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              className={fieldErrors.question ? inputErrorClass : inputClass}
            />
          </FormField>
          <FormField label="Answer (Markdown)" error={fieldErrors.answerMd}>
            <textarea
              placeholder="Answer (Markdown)"
              rows={4}
              value={answerMd}
              onChange={(e) => setAnswerMd(e.target.value)}
              className={fieldErrors.answerMd ? inputErrorClass : inputClass}
            />
          </FormField>
          <div className="flex gap-3">
            <FormField label="Category" error={fieldErrors.category}>
              <input
                placeholder="Category"
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className={fieldErrors.category ? inputErrorClass : inputClass}
              />
            </FormField>
            <FormField label="Sort order" error={fieldErrors.sortOrder}>
              <input
                type="number"
                min={0}
                max={9999}
                value={sortOrder}
                onChange={(e) => setSortOrder(Number(e.target.value))}
                className={`${fieldErrors.sortOrder ? inputErrorClass : inputClass} w-24`}
              />
            </FormField>
          </div>
          <PrimaryButton type="submit" disabled={saving}>
            {saving ? "Adding…" : "Add FAQ"}
          </PrimaryButton>
        </form>
      </Panel>

      {loading ? (
        <CardListSkeleton rows={5} />
      ) : (
        <ul className="space-y-3">
          {faqs.map((faq) => (
            <li key={faq.id}>
              <Panel padding="sm">
                <div className="flex items-start justify-between gap-4">
                  <div>
                    <p className="font-medium text-slate-900">{faq.question}</p>
                    <p className="text-sm text-slate-500">
                      {faq.category} · order {faq.sortOrder}
                    </p>
                  </div>
                  {canDeleteFaq(keycloak) && (
                    <button
                      type="button"
                      onClick={() => void handleDelete(faq.id)}
                      className="text-sm text-red-600 hover:text-red-800"
                    >
                      Delete
                    </button>
                  )}
                </div>
              </Panel>
            </li>
          ))}
        </ul>
      )}
    </AdminShell>
  );
}
