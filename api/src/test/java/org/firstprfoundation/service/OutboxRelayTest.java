package org.firstprfoundation.service;

import org.firstprfoundation.config.FprEventProperties;
import org.firstprfoundation.domain.OutboxEvent;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxRelayTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-06-01T12:00:00Z");

    @Mock
    private OutboxEventRepository outboxEventRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    private OutboxRelay outboxRelay;

    @BeforeEach
    void setUp() {
        FprEventProperties properties = new FprEventProperties(
                "fpr.events",
                "fpr.audit",
                "fpr.notifications",
                "fpr.revalidate",
                "fpr.dlx",
                "fpr.dlq");
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        outboxRelay = new OutboxRelay(outboxEventRepository, rabbitTemplate, properties, clock);
    }

    @Test
    void publishPendingEvents_publishesUnpublishedRowsAndMarksPublished() {
        OutboxEvent event = unpublishedEvent(EventTypes.PROGRAM_PUBLISHED, "{\"eventId\":\"test\"}");
        when(outboxEventRepository.findUnpublished()).thenReturn(List.of(event));

        outboxRelay.publishPendingEvents();

        verify(rabbitTemplate)
                .convertAndSend("fpr.events", EventTypes.PROGRAM_PUBLISHED, event.getPayload());
        assertThat(event.getPublishedAt()).isEqualTo(FIXED_INSTANT);
        verify(outboxEventRepository).save(event);
    }

    @Test
    void publishPendingEvents_secondRun_doesNotRepublishPublishedRows() {
        OutboxEvent event = unpublishedEvent(EventTypes.PROGRAM_PUBLISHED, "{\"eventId\":\"test\"}");
        when(outboxEventRepository.findUnpublished())
                .thenReturn(List.of(event))
                .thenReturn(List.of());

        outboxRelay.publishPendingEvents();
        outboxRelay.publishPendingEvents();

        verify(rabbitTemplate, times(1))
                .convertAndSend("fpr.events", EventTypes.PROGRAM_PUBLISHED, event.getPayload());
    }

    @Test
    void publishPendingEvents_noPendingRows_skipsRabbitPublish() {
        when(outboxEventRepository.findUnpublished()).thenReturn(List.of());

        outboxRelay.publishPendingEvents();

        verifyNoInteractions(rabbitTemplate);
        verify(outboxEventRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void publishPendingEvents_rabbitFailure_leavesRowUnpublished() {
        OutboxEvent event = unpublishedEvent(EventTypes.ANNOUNCEMENT_PUBLISHED, "{\"eventId\":\"fail\"}");
        when(outboxEventRepository.findUnpublished()).thenReturn(List.of(event));
        doThrow(new RuntimeException("broker down"))
                .when(rabbitTemplate)
                .convertAndSend("fpr.events", EventTypes.ANNOUNCEMENT_PUBLISHED, event.getPayload());

        outboxRelay.publishPendingEvents();

        assertThat(event.getPublishedAt()).isNull();
        verify(outboxEventRepository, never()).save(event);
    }

    @Test
    void publishPendingEvents_usesEventTypeAsRoutingKey() {
        OutboxEvent event = unpublishedEvent(EventTypes.ASSET_UPLOAD_CONFIRMED, "{\"eventId\":\"asset\"}");
        when(outboxEventRepository.findUnpublished()).thenReturn(List.of(event));

        outboxRelay.publishPendingEvents();

        ArgumentCaptor<String> routingKeyCaptor = ArgumentCaptor.forClass(String.class);
        verify(rabbitTemplate).convertAndSend(eq("fpr.events"), routingKeyCaptor.capture(), eq(event.getPayload()));
        assertThat(routingKeyCaptor.getValue()).isEqualTo(EventTypes.ASSET_UPLOAD_CONFIRMED);
    }

    private static OutboxEvent unpublishedEvent(String eventType, String payload) {
        OutboxEvent event = new OutboxEvent();
        event.setEventType(eventType);
        event.setPayload(payload);
        event.setCorrelationId("corr-" + UUID.randomUUID());
        return event;
    }
}
