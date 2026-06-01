package org.firstprfoundation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.domain.ProgramStatus;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.support.OutboxAssertions;
import org.firstprfoundation.support.TestSeedIds;
import org.firstprfoundation.web.dto.CreateAnnouncementRequest;
import org.firstprfoundation.web.dto.UpdateAnnouncementRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AnnouncementServiceTest {

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listPublished_excludesDrafts() {
        assertThat(announcementService.listPublished())
                .extracting(summary -> summary.title())
                .doesNotContain("Draft: Summer Newsletter");
    }

    @Test
    void listPublished_ordersPinnedFirst() {
        assertThat(announcementService.listPublished())
                .first()
                .satisfies(first -> assertThat(first.pinned()).isTrue());
    }

    @Test
    void create_pinnedDraft_emitsCreatedEvent() throws Exception {
        long before = outboxEventRepository.count();

        var created = announcementService.create(
                new CreateAnnouncementRequest("New fellowship update", "## Details", true));

        assertThat(created.status()).isEqualTo(ProgramStatus.DRAFT);
        assertThat(created.pinned()).isTrue();
        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);
        var event = outboxEventRepository.findAll().getLast();
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper, event, EventTypes.ANNOUNCEMENT_CREATED, "announcement");
    }

    @Test
    void publish_draftAnnouncement_setsPublishedAtAndEvent() throws Exception {
        long before = outboxEventRepository.count();

        var published = announcementService.publish(TestSeedIds.DRAFT_SUMMER_ANNOUNCEMENT);

        assertThat(published.status()).isEqualTo(ProgramStatus.PUBLISHED);
        assertThat(published.publishedAt()).isNotNull();
        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);
        var event = outboxEventRepository.findAll().getLast();
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper, event, EventTypes.ANNOUNCEMENT_PUBLISHED, "announcement");
    }

    @Test
    void update_pinnedFlag_preservedInResponse() {
        var updated = announcementService.update(
                TestSeedIds.SPRING_GRANT_ANNOUNCEMENT,
                new UpdateAnnouncementRequest(
                        "Spring Grant Cycle Opens March 1",
                        "## Updated body",
                        false));

        assertThat(updated.pinned()).isFalse();
        assertThat(updated.bodyMd()).contains("Updated body");
    }
}
