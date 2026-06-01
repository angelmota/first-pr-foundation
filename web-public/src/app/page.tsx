import { CtaBand } from "@/components/CtaBand";
import { HeroCarousel } from "@/components/HeroCarousel";
import { ImpactStats } from "@/components/ImpactStats";
import { NewsHighlight } from "@/components/NewsHighlight";
import { ProgramShowcase } from "@/components/ProgramShowcase";
import { fetchPublishedAnnouncements, fetchPublishedPrograms } from "@/lib/api";

export const dynamic = "force-dynamic";

export default async function Home() {
  const [programs, announcements] = await Promise.all([
    fetchPublishedPrograms(),
    fetchPublishedAnnouncements(),
  ]);

  return (
    <>
      <HeroCarousel />
      <ImpactStats />
      <ProgramShowcase programs={programs} />
      <NewsHighlight announcements={announcements} />
      <CtaBand />
    </>
  );
}
