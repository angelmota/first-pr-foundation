import Link from "next/link";
import type { SVGProps } from "react";

type LogoProps = {
  showTagline?: boolean;
  className?: string;
  href?: string;
};

function MergeGlyphMark(props: SVGProps<SVGSVGElement>) {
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

export function Logo({
  showTagline = false,
  className = "",
  href = "/",
}: LogoProps) {
  const content = (
    <span className={`inline-flex min-w-0 items-center gap-3 ${className}`}>
      <span className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-teal-800 to-teal-600 text-white shadow-sm sm:h-11 sm:w-11">
        <MergeGlyphMark className="h-[58%] w-[58%]" />
      </span>
      <span className="flex min-w-0 flex-col leading-tight">
        <span className="truncate text-base font-semibold tracking-tight text-slate-900 sm:text-lg">
          First <span className="font-bold text-teal-800">PR</span> Foundation
        </span>
        {showTagline && (
          <span className="truncate text-xs text-slate-500 sm:text-sm">Admin portal</span>
        )}
      </span>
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
