package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.ProgramStatus;

import java.time.Instant;
import java.util.UUID;

public record ProgramDetailResponse(
        UUID id,
        String slug,
        String title,
        String summary,
        String bodyMd,
        ProgramStatus status,
        String heroAssetKey,
        Instant publishedAt,
        Instant createdAt,
        Instant updatedAt) {
}
