package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.Banner;

import java.time.Instant;
import java.util.UUID;

public record BannerResponse(
        UUID id, String message, boolean active, Instant startsAt, Instant endsAt, Instant updatedAt) {

    public static BannerResponse from(Banner banner) {
        return new BannerResponse(
                banner.getId(),
                banner.getMessage(),
                banner.isActive(),
                banner.getStartsAt(),
                banner.getEndsAt(),
                banner.getUpdatedAt());
    }
}
