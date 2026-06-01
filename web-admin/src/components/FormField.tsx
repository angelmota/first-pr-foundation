import type { ReactNode } from "react";

export const inputClass = "admin-input";
export const inputErrorClass = "admin-input-error";

export function FormField({
  label,
  hint,
  error,
  children,
}: {
  label: string;
  hint?: string;
  error?: string;
  children: ReactNode;
}) {
  return (
    <label className="block space-y-1.5">
      <span className="text-sm font-medium text-slate-700">{label}</span>
      {hint && <span className="block text-xs text-slate-500">{hint}</span>}
      {children}
      {error && <span className="block text-xs text-red-600">{error}</span>}
    </label>
  );
}
