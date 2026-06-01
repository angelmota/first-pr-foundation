package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.Announcement;
import org.firstprfoundation.domain.ProgramStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AnnouncementMapperTest {

    @Test
    void toSummary_mapsAnnouncementFields() {
        Announcement announcement = announcement(
                "Spring Grant Cycle Opens March 1",
                ProgramStatus.PUBLISHED,
                true,
                Instant.parse("2026-02-10T09:00:00Z"));

        AnnouncementSummaryResponse summary = AnnouncementMapper.toSummary(announcement);

        assertThat(summary.title()).isEqualTo("Spring Grant Cycle Opens March 1");
        assertThat(summary.status()).isEqualTo(ProgramStatus.PUBLISHED);
        assertThat(summary.pinned()).isTrue();
        assertThat(summary.publishedAt()).isEqualTo(Instant.parse("2026-02-10T09:00:00Z"));
    }

    @Test
    void toDetail_includesBodyAndTimestamps() {
        Announcement announcement = announcement(
                "Draft update",
                ProgramStatus.DRAFT,
                false,
                null);
        announcement.setBodyMd("## Body");

        AnnouncementDetailResponse detail = AnnouncementMapper.toDetail(announcement);

        assertThat(detail.title()).isEqualTo("Draft update");
        assertThat(detail.bodyMd()).isEqualTo("## Body");
        assertThat(detail.status()).isEqualTo(ProgramStatus.DRAFT);
        assertThat(detail.pinned()).isFalse();
        assertThat(detail.publishedAt()).isNull();
    }

    private static Announcement announcement(
            String title, ProgramStatus status, boolean pinned, Instant publishedAt) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setBodyMd("Body");
        announcement.setStatus(status);
        announcement.setPinned(pinned);
        announcement.setPublishedAt(publishedAt);
        return announcement;
    }
}
