package org.firstprfoundation.worker.service;

import org.firstprfoundation.worker.events.EventTypes;
import org.firstprfoundation.worker.support.EventEnvelopeFactory;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RevalidatePathResolverTest {

    @Test
    void programPublished_includesListAndDetailPaths() {
        var envelope = EventEnvelopeFactory.programPublished(
                UUID.randomUUID(), "community-grants", "Community Grants");

        assertThat(RevalidatePathResolver.resolvePaths(envelope))
                .containsExactly("/programs", "/programs/community-grants");
    }

    @Test
    void announcementPublished_includesHomeAndNews() {
        var envelope = EventEnvelopeFactory.announcementPublished(UUID.randomUUID(), "Spring grants");

        assertThat(RevalidatePathResolver.resolvePaths(envelope)).containsExactly("/", "/news");
    }

    @Test
    void faqUpdated_revalidatesFaqPage() {
        var envelope = EventEnvelopeFactory.faqCreated(
                UUID.randomUUID(), "Who can apply?", "Grants");

        assertThat(RevalidatePathResolver.resolvePaths(envelope)).containsExactly("/faq");
    }

    @Test
    void bannerActivated_revalidatesHome() {
        var template = EventEnvelopeFactory.programPublished(UUID.randomUUID());
        var envelope = new org.firstprfoundation.worker.events.EventEnvelope(
                template.eventId(),
                EventTypes.BANNER_ACTIVATED,
                template.version(),
                template.occurredAt(),
                "banner",
                template.aggregateId(),
                template.actorSub(),
                template.correlationId(),
                template.payload());

        assertThat(RevalidatePathResolver.resolvePaths(envelope)).containsExactly("/");
    }

    @Test
    void unknownType_fallsBackToHome() {
        assertThat(RevalidatePathResolver.resolvePaths(EventEnvelopeFactory.unknownType(UUID.randomUUID())))
                .containsExactly("/");
    }
}
