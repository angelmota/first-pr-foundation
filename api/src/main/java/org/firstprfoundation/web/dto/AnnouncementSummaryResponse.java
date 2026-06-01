package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.Announcement;
import org.firstprfoundation.domain.ProgramStatus;

import java.time.Instant;
import java.util.UUID;

public record AnnouncementSummaryResponse(
        UUID id, String title, ProgramStatus status, boolean pinned, Instant publishedAt) {

    public static AnnouncementSummaryResponse from(Announcement announcement) {
        return new AnnouncementSummaryResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getStatus(),
                announcement.isPinned(),
                announcement.getPublishedAt());
    }
}
