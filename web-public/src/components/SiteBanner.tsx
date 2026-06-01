"use client";

import { useEffect, useState } from "react";
import { BannerSkeleton } from "@/components/LoadingSkeletons";

type ActiveBanner = {
  message: string;
};

export function SiteBanner() {
  const [banner, setBanner] = useState<ActiveBanner | null>(null);
  const [loading, setLoading] = useState(true);
  const [dismissed, setDismissed] = useState(false);

  useEffect(() => {
    async function load() {
      const base = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
      try {
        const response = await fetch(`${base}/api/v1/public/banners/active`, {
          cache: "no-store",
        });
        if (!response.ok) {
          return;
        }
        const data = (await response.json()) as ActiveBanner | null;
        if (data?.message) {
          setBanner(data);
        }
      } finally {
        setLoading(false);
      }
    }

    void load();
  }, []);

  if (loading) {
    return <BannerSkeleton />;
  }

  if (!banner || dismissed) {
    return null;
  }

  return (
    <div className="border-b border-amber-200/80 bg-amber-50/90 backdrop-blur-sm">
      <div className="site-shell flex items-center justify-between gap-4 py-3 text-sm text-amber-900">
        <p>{banner.message}</p>
        <button
          type="button"
          onClick={() => setDismissed(true)}
          className="shrink-0 text-amber-700 hover:text-amber-900"
        >
          Dismiss
        </button>
      </div>
    </div>
  );
}
