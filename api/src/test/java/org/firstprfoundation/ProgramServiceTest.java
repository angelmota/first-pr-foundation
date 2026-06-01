package org.firstprfoundation;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.domain.Program;
import org.firstprfoundation.domain.ProgramRepository;
import org.firstprfoundation.domain.ProgramStatus;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.exception.ConflictException;
import org.firstprfoundation.service.ProgramService;
import org.firstprfoundation.support.OutboxAssertions;
import org.firstprfoundation.web.dto.CreateProgramRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProgramServiceTest {

    @Autowired
    private ProgramService programService;

    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listPublished_excludesDraftPrograms() {
        assertThat(programService.listPublished()).hasSize(4);
        assertThat(programService.listPublished())
                .extracting(summary -> summary.slug())
                .containsExactlyInAnyOrder(
                        "community-grants",
                        "partnership-network",
                        "civic-education",
                        "rural-health-grants");
    }

    @Test
    void getPublishedBySlug_draftSlug_throwsNotFound() {
        assertThatThrownBy(() -> programService.getPublishedBySlug("youth-leadership"))
                .hasMessageContaining("youth-leadership");
    }

    @Test
    void publish_draftProgram_makesVisiblePublicly() {
        Program draft = programRepository.findBySlug("youth-leadership").orElseThrow();
        programService.publish(draft.getId());

        assertThat(programService.listPublished()).hasSize(5);
        assertThat(programService.getPublishedBySlug("youth-leadership").title())
                .isEqualTo("Youth Leadership Initiative");
    }

    @Test
    void create_duplicateSlug_throwsConflict() {
        assertThatThrownBy(() -> programService.create(
                        new CreateProgramRequest(
                                "community-grants",
                                "Duplicate",
                                "Summary",
                                "# Body")))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("community-grants");
    }

    @Test
    void publish_setsPublishedAt() {
        Program draft = programRepository.findBySlug("youth-leadership").orElseThrow();

        var published = programService.publish(draft.getId());

        assertThat(published.status()).isEqualTo(ProgramStatus.PUBLISHED);
        assertThat(published.publishedAt()).isNotNull();
    }

    @Test
    void attachHeroAsset_persistsKeyAndOutboxEvent() throws Exception {
        Program draft = programRepository.findBySlug("youth-leadership").orElseThrow();
        long before = outboxEventRepository.count();

        var updated = programService.attachHeroAsset(draft.getId(), "programs/test-hero.jpg");

        assertThat(updated.heroAssetKey()).isEqualTo("programs/test-hero.jpg");
        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);
        var latest = outboxEventRepository.findAll().stream()
                .filter(e -> EventTypes.ASSET_UPLOAD_CONFIRMED.equals(e.getEventType()))
                .reduce((first, second) -> second)
                .orElseThrow();
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper, latest, EventTypes.ASSET_UPLOAD_CONFIRMED, "program");
    }

    @Test
    void listPublished_futurePublishedAt_excluded() {
        Program program = new Program();
        program.setSlug("future-program");
        program.setTitle("Future Program");
        program.setSummary("Not yet live");
        program.setBodyMd("Scheduled");
        program.setStatus(ProgramStatus.PUBLISHED);
        program.setPublishedAt(Instant.parse("2099-01-01T00:00:00Z"));
        programRepository.save(program);

        assertThat(programService.listPublished())
                .extracting(summary -> summary.slug())
                .doesNotContain("future-program");
    }
}
