import type { ReactNode } from "react";

type PanelProps = {
  children: ReactNode;
  className?: string;
  padding?: "sm" | "md" | "lg";
  hover?: boolean;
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
  hover = false,
}: PanelProps) {
  return (
    <div
      className={[
        "rounded-2xl border border-slate-200/80 bg-white/90 shadow-sm ring-1 ring-slate-900/[0.04] backdrop-blur-sm",
        paddingClass[padding],
        hover
          ? "transition duration-200 hover:-translate-y-0.5 hover:border-teal-200/80 hover:shadow-md hover:ring-teal-900/[0.06]"
          : "",
        className,
      ].join(" ")}
    >
      {children}
    </div>
  );
}
