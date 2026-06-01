package org.firstprfoundation;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.config.FprEventProperties;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.service.OutboxRelay;
import org.firstprfoundation.service.ProgramService;
import org.firstprfoundation.support.OutboxAssertions;
import org.firstprfoundation.support.TestSeedIds;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/**
 * API side of the async pipeline: publish → outbox → relay hands off a catalog envelope
 * to RabbitMQ. Pair with {@code worker.AsyncEventSliceIntegrationTest} for consumer effects.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OutboxWorkerHandoffIntegrationTest {

    private static final FprEventProperties EVENT_PROPERTIES = new FprEventProperties(
            "fpr.events",
            "fpr.audit",
            "fpr.notifications",
            "fpr.revalidate",
            "fpr.dlx",
            "fpr.dlq");

    @Autowired
    private ProgramService programService;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private Clock clock;

    @MockBean
    private RabbitTemplate rabbitTemplate;

    private OutboxRelay outboxRelay;

    @BeforeEach
    void setUpRelay() {
        outboxRelay = new OutboxRelay(outboxEventRepository, rabbitTemplate, EVENT_PROPERTIES, clock);
    }

    @Test
    void publishProgram_relayDeliversCatalogEnvelopeForWorkerConsumers() throws Exception {
        programService.publish(TestSeedIds.YOUTH_LEADERSHIP_PROGRAM);
        assertThat(outboxEventRepository.findUnpublished()).hasSize(1);

        outboxRelay.publishPendingEvents();

        var unpublished = outboxEventRepository.findUnpublished();
        assertThat(unpublished).isEmpty();

        var published = outboxEventRepository.findAll().stream()
                .filter(event -> EventTypes.PROGRAM_PUBLISHED.equals(event.getEventType()))
                .findFirst()
                .orElseThrow();

        verify(rabbitTemplate)
                .convertAndSend(
                        eq(EVENT_PROPERTIES.exchange()),
                        eq(EventTypes.PROGRAM_PUBLISHED),
                        eq(published.getPayload()));

        OutboxAssertions.assertEnvelopeSchema(
                objectMapper, published, EventTypes.PROGRAM_PUBLISHED, "program");
        OutboxAssertions.assertRoutingKeyMatchesCatalog(objectMapper, published);
    }
}
