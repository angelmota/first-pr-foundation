package org.firstprfoundation.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.firstprfoundation.domain.OutboxEvent;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventEnvelope;
import org.firstprfoundation.events.EventTypes;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public OutboxService(
            OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper, Clock clock) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public void append(
            String type,
            String aggregateType,
            UUID aggregateId,
            String actorSub,
            String correlationId,
            Map<String, Object> payloadFields) {
        UUID eventId = UUID.randomUUID();
        ObjectNode payload = objectMapper.valueToTree(payloadFields);

        EventEnvelope envelope = new EventEnvelope(
                eventId,
                type,
                EventTypes.VERSION,
                clock.instant(),
                aggregateType,
                aggregateId,
                actorSub,
                correlationId,
                payload);

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventType(type);
        outboxEvent.setCorrelationId(correlationId);
        try {
            outboxEvent.setPayload(objectMapper.writeValueAsString(envelope));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize event envelope", ex);
        }
        outboxEventRepository.save(outboxEvent);
    }
}
