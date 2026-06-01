package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.Announcement;

import java.time.Instant;
import java.util.UUID;

public record AnnouncementDetailResponse(
        UUID id,
        String title,
        String bodyMd,
        org.firstprfoundation.domain.ProgramStatus status,
        boolean pinned,
        Instant publishedAt,
        Instant createdAt,
        Instant updatedAt) {

    public static AnnouncementDetailResponse from(Announcement announcement) {
        return new AnnouncementDetailResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getBodyMd(),
                announcement.getStatus(),
                announcement.isPinned(),
                announcement.getPublishedAt(),
                announcement.getCreatedAt(),
                announcement.getUpdatedAt());
    }
}
