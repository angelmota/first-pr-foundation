package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.ProgramStatus;

import java.time.Instant;
import java.util.UUID;

public record ProgramSummaryResponse(
        UUID id,
        String slug,
        String title,
        String summary,
        ProgramStatus status,
        Instant publishedAt) {
}
