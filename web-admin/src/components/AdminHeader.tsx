import { AdminNav } from "@/components/AdminNav";
import { Logo } from "@/components/Logo";

export function AdminHeader() {
  return (
    <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/95 shadow-sm backdrop-blur-md">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-6 py-3 sm:gap-6 sm:py-4">
        <Logo showTagline />
        <AdminNav />
      </div>
    </header>
  );
}
