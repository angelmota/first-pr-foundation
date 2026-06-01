package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.ProgramStatus;
import org.firstprfoundation.support.TestFixtures;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ProgramMapperTest {

    @Test
    void toSummary_mapsPublishedProgramFields() {
        var program = TestFixtures.publishedProgram();
        program.setSlug("community-grants");
        program.setTitle("Community Grants Program");
        program.setSummary("Neighborhood-led projects.");
        program.setPublishedAt(Instant.parse("2026-01-15T10:00:00Z"));

        ProgramSummaryResponse summary = ProgramMapper.toSummary(program);

        assertThat(summary.id()).isEqualTo(program.getId());
        assertThat(summary.slug()).isEqualTo("community-grants");
        assertThat(summary.title()).isEqualTo("Community Grants Program");
        assertThat(summary.summary()).isEqualTo("Neighborhood-led projects.");
        assertThat(summary.status()).isEqualTo(ProgramStatus.PUBLISHED);
        assertThat(summary.publishedAt()).isEqualTo(Instant.parse("2026-01-15T10:00:00Z"));
    }

    @Test
    void toDetail_includesBodyAndTimestamps() {
        var program = TestFixtures.draftProgram();
        program.setBodyMd("# Overview");
        program.setHeroAssetKey("programs/hero.jpg");

        ProgramDetailResponse detail = ProgramMapper.toDetail(program);

        assertThat(detail.bodyMd()).isEqualTo("# Overview");
        assertThat(detail.heroAssetKey()).isEqualTo("programs/hero.jpg");
        assertThat(detail.status()).isEqualTo(ProgramStatus.DRAFT);
    }
}
