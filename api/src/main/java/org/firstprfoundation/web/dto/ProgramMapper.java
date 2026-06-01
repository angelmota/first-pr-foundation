package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.Program;

public final class ProgramMapper {

    private ProgramMapper() {
    }

    public static ProgramSummaryResponse toSummary(Program program) {
        return new ProgramSummaryResponse(
                program.getId(),
                program.getSlug(),
                program.getTitle(),
                program.getSummary(),
                program.getStatus(),
                program.getPublishedAt());
    }

    public static ProgramDetailResponse toDetail(Program program) {
        return new ProgramDetailResponse(
                program.getId(),
                program.getSlug(),
                program.getTitle(),
                program.getSummary(),
                program.getBodyMd(),
                program.getStatus(),
                program.getHeroAssetKey(),
                program.getPublishedAt(),
                program.getCreatedAt(),
                program.getUpdatedAt());
    }
}
