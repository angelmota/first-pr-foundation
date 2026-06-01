import type { ReactNode } from "react";

type PanelProps = {
  children: ReactNode;
  className?: string;
  padding?: "sm" | "md" | "lg";
};

const paddingClass = {
  sm: "p-5",
  md: "p-6 sm:p-8",
  lg: "p-8 sm:p-10",
};

export function Panel({
  children,
  className = "",
  padding = "md",
}: PanelProps) {
  return (
    <div
      className={[
        "rounded-2xl border border-slate-200/80 bg-white/90 shadow-sm ring-1 ring-slate-900/[0.04] backdrop-blur-sm",
        paddingClass[padding],
        className,
      ].join(" ")}
    >
      {children}
    </div>
  );
}
