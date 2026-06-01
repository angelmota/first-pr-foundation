package org.firstprfoundation.worker.support;

import org.firstprfoundation.worker.events.EventTypes;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EventEnvelopeFactoryTest {

    @Test
    void programPublished_includesCatalogTypeAndPayload() {
        UUID id = UUID.randomUUID();

        var envelope = EventEnvelopeFactory.programPublished(id);

        assertThat(envelope.type()).isEqualTo(EventTypes.PROGRAM_PUBLISHED);
        assertThat(envelope.aggregateType()).isEqualTo("program");
        assertThat(envelope.aggregateId()).isEqualTo(id);
        assertThat(envelope.payload().get("status").asText()).isEqualTo("PUBLISHED");
    }
}
