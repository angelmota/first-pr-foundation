package org.firstprfoundation.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.firstprfoundation.events.EventTypes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EventEnvelopeTest {

    private static ObjectMapper objectMapper;

    @BeforeAll
    static void setUpMapper() {
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    @Test
    void jsonRoundTrip_preservesCatalogFields() throws Exception {
        UUID eventId = UUID.fromString("f0000000-0000-4000-8000-000000000001");
        UUID aggregateId = UUID.fromString("a1000000-0000-4000-8000-000000000001");
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("slug", "community-grants");
        payload.put("status", "PUBLISHED");

        EventEnvelope original = new EventEnvelope(
                eventId,
                EventTypes.PROGRAM_PUBLISHED,
                EventTypes.VERSION,
                Instant.parse("2026-03-01T12:00:00Z"),
                "program",
                aggregateId,
                "test-actor",
                "corr-456",
                payload);

        String json = objectMapper.writeValueAsString(original);
        EventEnvelope parsed = objectMapper.readValue(json, EventEnvelope.class);

        assertThat(parsed.eventId()).isEqualTo(eventId);
        assertThat(parsed.type()).isEqualTo(EventTypes.PROGRAM_PUBLISHED);
        assertThat(parsed.version()).isEqualTo(1);
        assertThat(parsed.occurredAt()).isEqualTo(Instant.parse("2026-03-01T12:00:00Z"));
        assertThat(parsed.aggregateType()).isEqualTo("program");
        assertThat(parsed.aggregateId()).isEqualTo(aggregateId);
        assertThat(parsed.actorSub()).isEqualTo("test-actor");
        assertThat(parsed.correlationId()).isEqualTo("corr-456");
        assertThat(parsed.payload().get("slug").asText()).isEqualTo("community-grants");
    }
}
