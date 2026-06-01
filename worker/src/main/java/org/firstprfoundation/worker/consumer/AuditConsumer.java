package org.firstprfoundation.worker.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.worker.domain.AuditEvent;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.repository.AuditEventRepository;
import org.firstprfoundation.worker.service.EventActionMapper;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
public class AuditConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuditConsumer.class);

    private final ObjectMapper objectMapper;
    private final IdempotencyService idempotencyService;
    private final AuditEventRepository auditEventRepository;
    private final Clock clock;

    public AuditConsumer(
            ObjectMapper objectMapper,
            IdempotencyService idempotencyService,
            AuditEventRepository auditEventRepository,
            Clock clock) {
        this.objectMapper = objectMapper;
        this.idempotencyService = idempotencyService;
        this.auditEventRepository = auditEventRepository;
        this.clock = clock;
    }

    @RabbitListener(queues = "${fpr.events.audit-queue}")
    public void consume(String body) {
        EventEnvelope envelope = parseEnvelope(body);
        idempotencyService.processOnce(
                envelope.eventId(), IdempotencyService.CONSUMER_AUDIT, ignored -> writeAuditEvent(envelope));
    }

    private void writeAuditEvent(EventEnvelope envelope) {
        AuditEvent auditEvent = AuditEvent.create(
                envelope.eventId(),
                envelope.actorSub(),
                EventActionMapper.toAction(envelope.type()),
                envelope.aggregateType(),
                envelope.aggregateId(),
                envelope.occurredAt(),
                Instant.now(clock));
        auditEventRepository.save(auditEvent);
        log.info("Recorded audit event {} for {}", envelope.type(), envelope.eventId());
    }

    private EventEnvelope parseEnvelope(String body) {
        try {
            return objectMapper.readValue(body, EventEnvelope.class);
        } catch (Exception ex) {
            log.error("Failed to parse audit message: {}", ex.getMessage());
            throw new IllegalArgumentException("Invalid event envelope", ex);
        }
    }
}
