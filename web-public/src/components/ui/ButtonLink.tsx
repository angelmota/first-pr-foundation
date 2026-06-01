import Link from "next/link";
import type { ReactNode } from "react";

type ButtonLinkProps = {
  href: string;
  children: ReactNode;
  variant?: "primary" | "secondary" | "ghost";
};

const variants = {
  primary:
    "bg-teal-800 text-white shadow-sm ring-1 ring-teal-900/10 hover:bg-teal-700",
  secondary:
    "border border-slate-200 bg-white text-teal-900 shadow-sm ring-1 ring-slate-900/[0.04] hover:border-teal-200 hover:bg-teal-50/60",
  ghost: "text-teal-800 hover:bg-teal-50/80 hover:text-teal-900",
};

export function ButtonLink({ href, children, variant = "primary" }: ButtonLinkProps) {
  return (
    <Link
      href={href}
      className={`inline-flex items-center justify-center rounded-xl px-4 py-2.5 text-sm font-medium transition ${variants[variant]}`}
    >
      {children}
    </Link>
  );
}

export function TextLink({
  href,
  children,
  className = "",
}: {
  href: string;
  children: ReactNode;
  className?: string;
}) {
  return (
    <Link
      href={href}
      className={`text-sm font-medium text-teal-800 transition hover:text-teal-950 ${className}`}
    >
      {children}
    </Link>
  );
}
