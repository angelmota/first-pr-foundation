package org.firstprfoundation.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.domain.OutboxEvent;
import org.firstprfoundation.events.EventEnvelope;

import static org.assertj.core.api.Assertions.assertThat;

public final class OutboxAssertions {

    private OutboxAssertions() {
    }

    public static EventEnvelope parseEnvelope(ObjectMapper objectMapper, OutboxEvent event) throws Exception {
        return objectMapper.readValue(event.getPayload(), EventEnvelope.class);
    }

    public static void assertEnvelopeSchema(
            ObjectMapper objectMapper, OutboxEvent event, String expectedType, String expectedAggregateType)
            throws Exception {
        EventEnvelope envelope = parseEnvelope(objectMapper, event);
        assertThat(envelope.eventId()).isNotNull();
        assertThat(envelope.type()).isEqualTo(expectedType);
        assertThat(envelope.version()).isEqualTo(1);
        assertThat(envelope.occurredAt()).isNotNull();
        assertThat(envelope.aggregateType()).isEqualTo(expectedAggregateType);
        assertThat(envelope.aggregateId()).isNotNull();
        assertThat(envelope.actorSub()).isNotNull();
        assertThat(envelope.correlationId()).isNotNull();
        assertThat(envelope.payload()).isNotNull();
        assertThat(event.getEventType()).isEqualTo(expectedType);
    }

    /** Routing key equals envelope {@code type} per {@code docs/EVENT_CATALOG.md}. */
    public static void assertRoutingKeyMatchesCatalog(ObjectMapper objectMapper, OutboxEvent event)
            throws Exception {
        EventEnvelope envelope = parseEnvelope(objectMapper, event);
        assertThat(event.getEventType())
                .as("RabbitMQ routing key must match envelope type")
                .isEqualTo(envelope.type());
    }
}
