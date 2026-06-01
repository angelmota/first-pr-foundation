import Link from "next/link";
import type { SVGProps } from "react";

type LogoProps = {
  variant?: "full" | "mark";
  showTagline?: boolean;
  className?: string;
  href?: string;
};

/** PR merge paths shared by the icon mark. */
export function MergeGlyphMark(props: SVGProps<SVGSVGElement>) {
  return (
    <svg viewBox="0 0 24 24" fill="none" aria-hidden="true" {...props}>
      <circle cx="6.5" cy="8" r="2" fill="currentColor" />
      <circle cx="6.5" cy="16" r="2" fill="currentColor" />
      <path
        d="M8.5 8h4.2a2.8 2.8 0 0 1 2.8 2.8v2.4a2.8 2.8 0 0 1-2.8 2.8H8.5"
        stroke="currentColor"
        strokeWidth="1.75"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M8.5 16h4.2a2.8 2.8 0 0 0 2.8-2.8v-2.4a2.8 2.8 0 0 0-2.8-2.8H8.5"
        stroke="currentColor"
        strokeWidth="1.75"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M17 12h3.5m0 0-1.4-1.4M20.5 12l-1.4 1.4"
        stroke="currentColor"
        strokeWidth="1.75"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

function LogoMark({ className }: { className?: string }) {
  return (
    <span
      className={`inline-flex shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-teal-800 to-teal-600 text-white shadow-sm ${className ?? ""}`}
    >
      <MergeGlyphMark className="h-[58%] w-[58%]" />
    </span>
  );
}

function LogoWordmark({ showTagline }: { showTagline?: boolean }) {
  return (
    <span className="flex min-w-0 flex-col leading-tight">
      <span className="truncate text-[1.05rem] font-semibold tracking-tight text-slate-900 sm:text-lg">
        First{" "}
        <span className="font-bold text-teal-800">PR</span>
        <span className="font-semibold text-slate-800"> Foundation</span>
      </span>
      {showTagline && (
        <span className="truncate text-xs text-slate-500 sm:text-sm">
          Grants, partnerships, and public education
        </span>
      )}
    </span>
  );
}

export function Logo({
  variant = "full",
  showTagline = false,
  className = "",
  href = "/",
}: LogoProps) {
  const content =
    variant === "mark" ? (
      <LogoMark className="h-10 w-10" />
    ) : (
      <span className={`inline-flex min-w-0 items-center gap-3 ${className}`}>
        <LogoMark className="h-11 w-11" />
        <LogoWordmark showTagline={showTagline} />
      </span>
    );

  if (href) {
    return (
      <Link href={href} className="inline-flex min-w-0 items-center rounded-lg outline-offset-4 hover:opacity-95">
        {content}
      </Link>
    );
  }

  return content;
}

/** Inline SVG export for static files and non-React contexts. */
export function LogoSvg({ variant = "full" }: { variant?: "full" | "mark" }) {
  if (variant === "mark") {
    return (
      <svg
        xmlns="http://www.w3.org/2000/svg"
        viewBox="0 0 48 48"
        role="img"
        aria-label="First PR Foundation"
      >
        <title>First PR Foundation</title>
        <defs>
          <linearGradient id="fpr-mark-gradient" x1="8" y1="6" x2="40" y2="42" gradientUnits="userSpaceOnUse">
            <stop stopColor="#115e59" />
            <stop offset="1" stopColor="#0d9488" />
          </linearGradient>
        </defs>
        <rect width="48" height="48" rx="12" fill="url(#fpr-mark-gradient)" />
        <g transform="translate(12 12)" stroke="#fff" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="6.5" cy="6" r="2" fill="#fff" stroke="none" />
          <circle cx="6.5" cy="18" r="2" fill="#fff" stroke="none" />
          <path d="M8.5 6h4.2a2.8 2.8 0 0 1 2.8 2.8v2.4a2.8 2.8 0 0 1-2.8 2.8H8.5" />
          <path d="M8.5 18h4.2a2.8 2.8 0 0 0 2.8-2.8v-2.4a2.8 2.8 0 0 0-2.8-2.8H8.5" />
          <path d="M17 12h3.5m0 0-1.4-1.4M20.5 12l-1.4 1.4" />
        </g>
      </svg>
    );
  }

  return (
    <svg
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 320 48"
      role="img"
      aria-label="First PR Foundation"
    >
      <title>First PR Foundation</title>
      <defs>
        <linearGradient id="fpr-logo-gradient" x1="0" y1="0" x2="48" y2="48" gradientUnits="userSpaceOnUse">
          <stop stopColor="#115e59" />
          <stop offset="1" stopColor="#0d9488" />
        </linearGradient>
      </defs>
      <rect width="48" height="48" rx="12" fill="url(#fpr-logo-gradient)" />
      <g transform="translate(12 12)" stroke="#fff" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">
        <circle cx="6.5" cy="6" r="2" fill="#fff" stroke="none" />
        <circle cx="6.5" cy="18" r="2" fill="#fff" stroke="none" />
        <path d="M8.5 6h4.2a2.8 2.8 0 0 1 2.8 2.8v2.4a2.8 2.8 0 0 1-2.8 2.8H8.5" />
        <path d="M8.5 18h4.2a2.8 2.8 0 0 0 2.8-2.8v-2.4a2.8 2.8 0 0 0-2.8-2.8H8.5" />
        <path d="M17 12h3.5m0 0-1.4-1.4M20.5 12l-1.4 1.4" />
      </g>
      <text x="60" y="21" fill="#0f172a" fontFamily="system-ui, -apple-system, Segoe UI, sans-serif" fontSize="18" fontWeight="600">
        First <tspan fill="#115e59" fontWeight="700">PR</tspan> Foundation
      </text>
      <text x="60" y="38" fill="#64748b" fontFamily="system-ui, -apple-system, Segoe UI, sans-serif" fontSize="11">
        Grants, partnerships, and public education
      </text>
    </svg>
  );
}
