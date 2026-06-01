import Link from "next/link";

export default function ProgramNotFound() {
  return (
    <section className="space-y-4">
      <h1 className="text-2xl font-bold text-slate-900">Program not found</h1>
      <p className="text-slate-600">
        This program may be unpublished or no longer available.
      </p>
      <Link href="/programs" className="text-teal-700 hover:text-teal-900">
        Back to programs
      </Link>
    </section>
  );
}
