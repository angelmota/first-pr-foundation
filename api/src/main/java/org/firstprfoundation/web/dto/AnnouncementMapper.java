package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.Announcement;

public final class AnnouncementMapper {

    private AnnouncementMapper() {
    }

    public static AnnouncementSummaryResponse toSummary(Announcement announcement) {
        return AnnouncementSummaryResponse.from(announcement);
    }

    public static AnnouncementDetailResponse toDetail(Announcement announcement) {
        return AnnouncementDetailResponse.from(announcement);
    }
}
