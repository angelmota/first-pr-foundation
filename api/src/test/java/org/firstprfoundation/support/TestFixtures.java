package org.firstprfoundation.support;

import org.firstprfoundation.domain.Announcement;
import org.firstprfoundation.domain.Banner;
import org.firstprfoundation.domain.Faq;
import org.firstprfoundation.domain.Program;
import org.firstprfoundation.domain.ProgramStatus;

import java.time.Instant;
import java.util.UUID;

/** Builders for domain entities in unit and integration tests. */
public final class TestFixtures {

    private TestFixtures() {
    }

    public static Program draftProgram() {
        Program program = new Program();
        program.setId(UUID.randomUUID());
        program.setSlug("test-program");
        program.setTitle("Test Program");
        program.setSummary("Summary for tests.");
        program.setBodyMd("# Body");
        program.setStatus(ProgramStatus.DRAFT);
        return program;
    }

    public static Program publishedProgram() {
        Program program = draftProgram();
        program.setStatus(ProgramStatus.PUBLISHED);
        program.setPublishedAt(Instant.parse("2026-01-15T10:00:00Z"));
        return program;
    }

    public static Announcement draftAnnouncement() {
        Announcement announcement = new Announcement();
        announcement.setTitle("Test Announcement");
        announcement.setBodyMd("## Body");
        announcement.setStatus(ProgramStatus.DRAFT);
        announcement.setPinned(false);
        return announcement;
    }

    public static Faq faq() {
        Faq faq = new Faq();
        faq.setQuestion("Who can apply?");
        faq.setAnswerMd("Registered nonprofits.");
        faq.setCategory("Grants");
        faq.setSortOrder(1);
        return faq;
    }

    public static Banner activeBanner() {
        Banner banner = new Banner();
        banner.setMessage("Test banner message");
        banner.setActive(true);
        banner.setStartsAt(Instant.parse("2026-01-01T00:00:00Z"));
        banner.setEndsAt(Instant.parse("2026-12-31T23:59:59Z"));
        return banner;
    }
}
