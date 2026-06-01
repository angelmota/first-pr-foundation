package org.firstprfoundation.worker.consumer;

import org.firstprfoundation.worker.config.AppConfig;
import org.firstprfoundation.worker.domain.AuditEvent;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.repository.AuditEventRepository;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.firstprfoundation.worker.support.ConsumerTestSupport;
import org.firstprfoundation.worker.support.EventEnvelopeFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.Clock;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({IdempotencyService.class, AppConfig.class})
@ActiveProfiles("test")
class AuditConsumerIntegrationTest {

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Autowired
    private IdempotencyService idempotencyService;

    @Autowired
    private Clock clock;

    private AuditConsumer auditConsumer;

    @BeforeEach
    void setUpConsumer() {
        auditConsumer = new AuditConsumer(
                ConsumerTestSupport.OBJECT_MAPPER,
                idempotencyService,
                auditEventRepository,
                clock);
    }

    @Test
    void consume_programPublished_persistsAuditRowWithActorSub() throws Exception {
        UUID aggregateId = UUID.randomUUID();
        EventEnvelope envelope = EventEnvelopeFactory.programPublished(aggregateId);

        auditConsumer.consume(ConsumerTestSupport.toJson(envelope));

        AuditEvent saved = auditEventRepository.findByEventId(envelope.eventId()).orElseThrow();
        assertThat(saved.getActorSub()).isEqualTo("test-subject");
        assertThat(saved.getAction()).isEqualTo("PROGRAM_PUBLISHED");
        assertThat(saved.getEntityType()).isEqualTo("program");
        assertThat(saved.getEventId()).isEqualTo(envelope.eventId());
    }

    @Test
    void consume_duplicateDelivery_skipsSecondAuditRow() throws Exception {
        UUID eventId = UUID.randomUUID();
        EventEnvelope envelope =
                EventEnvelopeFactory.withEventId(EventEnvelopeFactory.programPublished(UUID.randomUUID()), eventId);
        String body = ConsumerTestSupport.toJson(envelope);

        auditConsumer.consume(body);
        auditConsumer.consume(body);

        assertThat(auditEventRepository.count()).isEqualTo(1);
    }

    @Test
    void consume_malformedJson_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> auditConsumer.consume("{not-json"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid event envelope");
    }
}
