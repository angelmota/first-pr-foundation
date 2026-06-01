"use client";

import Link from "next/link";
import { useKeycloak } from "@react-keycloak/web";
import { useEffect } from "react";
import type { ReactNode } from "react";
import { AuthLoadingSkeleton } from "@/components/LoadingSkeletons";

export function AdminShell({ children }: { children: ReactNode }) {
  const { keycloak, initialized } = useKeycloak();

  useEffect(() => {
    if (initialized && !keycloak.authenticated) {
      void keycloak.login();
    }
  }, [initialized, keycloak]);

  if (!initialized) {
    return <AuthLoadingSkeleton message="Connecting to Keycloak…" />;
  }

  if (!keycloak.authenticated) {
    return <AuthLoadingSkeleton message="Redirecting to login…" />;
  }

  return <>{children}</>;
}

export function StatusBadge({ status }: { status: string }) {
  const styles: Record<string, string> = {
    DRAFT: "bg-amber-50 text-amber-900 ring-amber-100",
    PUBLISHED: "bg-emerald-50 text-emerald-900 ring-emerald-100",
    ARCHIVED: "bg-slate-100 text-slate-700 ring-slate-200",
  };

  return (
    <span
      className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-semibold uppercase tracking-wide ring-1 ${styles[status] ?? "bg-slate-100 text-slate-700 ring-slate-200"}`}
    >
      {status}
    </span>
  );
}

export function PageHeader({
  title,
  description,
  action,
}: {
  title: string;
  description?: string;
  action?: ReactNode;
}) {
  return (
    <div className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal-800">
          Admin
        </p>
        <h1 className="mt-2 text-3xl font-semibold tracking-tight text-slate-900">{title}</h1>
        {description && (
          <p className="mt-2 max-w-2xl text-slate-600">{description}</p>
        )}
      </div>
      {action && <div className="shrink-0">{action}</div>}
    </div>
  );
}

export function PrimaryButton({
  href,
  onClick,
  children,
  disabled,
  type = "button",
}: {
  href?: string;
  onClick?: () => void;
  children: ReactNode;
  disabled?: boolean;
  type?: "button" | "submit";
}) {
  if (href) {
    return (
      <Link href={href} className="btn-primary">
        {children}
      </Link>
    );
  }

  return (
    <button type={type} onClick={onClick} disabled={disabled} className="btn-primary">
      {children}
    </button>
  );
}

export function SecondaryButton({
  href,
  onClick,
  children,
  disabled,
  type = "button",
}: {
  href?: string;
  onClick?: () => void;
  children: ReactNode;
  disabled?: boolean;
  type?: "button" | "submit";
}) {
  if (href) {
    return (
      <Link href={href} className="btn-secondary">
        {children}
      </Link>
    );
  }

  return (
    <button type={type} onClick={onClick} disabled={disabled} className="btn-secondary">
      {children}
    </button>
  );
}

export function SuccessButton({
  onClick,
  children,
  disabled,
}: {
  onClick?: () => void;
  children: ReactNode;
  disabled?: boolean;
}) {
  return (
    <button type="button" onClick={onClick} disabled={disabled} className="btn-success">
      {children}
    </button>
  );
}

export function TextActionLink({
  href,
  onClick,
  children,
  className = "",
}: {
  href?: string;
  onClick?: () => void;
  children: ReactNode;
  className?: string;
}) {
  if (href) {
    return (
      <Link href={href} className={`link-action ${className}`}>
        {children}
      </Link>
    );
  }

  return (
    <button type="button" onClick={onClick} className={`link-action ${className}`}>
      {children}
    </button>
  );
}

export function Alert({
  variant,
  children,
  className = "",
}: {
  variant: "error" | "success";
  children: ReactNode;
  className?: string;
}) {
  return (
    <p className={`${variant === "error" ? "alert-error" : "alert-success"} ${className}`}>
      {children}
    </p>
  );
}

export function DataTable({ children }: { children: ReactNode }) {
  return <div className="admin-table">{children}</div>;
}
