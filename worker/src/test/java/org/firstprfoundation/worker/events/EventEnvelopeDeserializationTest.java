package org.firstprfoundation.worker.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventEnvelopeDeserializationTest {

    private static ObjectMapper objectMapper;

    @BeforeAll
    static void setUpMapper() {
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    @Test
    void readValue_unknownEventType_preservesTypeForSafeHandling() throws Exception {
        String json =
                """
                {
                  "eventId": "f0000000-0000-4000-8000-000000000099",
                  "type": "content.unknown.future",
                  "version": 1,
                  "occurredAt": "2026-03-01T12:00:00Z",
                  "aggregateType": "program",
                  "aggregateId": "a1000000-0000-4000-8000-000000000001",
                  "actorSub": "test-subject",
                  "correlationId": "corr-unknown",
                  "payload": {}
                }
                """;

        EventEnvelope envelope = objectMapper.readValue(json, EventEnvelope.class);

        assertThat(envelope.type()).isEqualTo("content.unknown.future");
        assertThat(org.firstprfoundation.worker.service.RevalidatePathResolver.resolvePaths(envelope))
                .containsExactly("/");
    }

    @Test
    void readValue_malformedJson_throwsException() {
        assertThatThrownBy(() -> objectMapper.readValue("{not-json", EventEnvelope.class))
                .isInstanceOf(Exception.class);
    }
}
