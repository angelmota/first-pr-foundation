package org.firstprfoundation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.support.OutboxAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OutboxServiceTest {

    @Autowired
    private OutboxService outboxService;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void append_persistsCatalogEnvelopeFields() throws Exception {
        UUID aggregateId = UUID.randomUUID();
        long before = outboxEventRepository.count();

        outboxService.append(
                EventTypes.PROGRAM_CREATED,
                "program",
                aggregateId,
                "test-actor",
                "corr-123",
                Map.of("slug", "demo-slug", "title", "Demo", "status", "DRAFT"));

        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);
        var event = outboxEventRepository.findAll().getLast();
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper, event, EventTypes.PROGRAM_CREATED, "program");

        var envelope = OutboxAssertions.parseEnvelope(objectMapper, event);
        assertThat(envelope.aggregateId()).isEqualTo(aggregateId);
        assertThat(envelope.actorSub()).isEqualTo("test-actor");
        assertThat(envelope.correlationId()).isEqualTo("corr-123");
        assertThat(envelope.payload().get("slug").asText()).isEqualTo("demo-slug");
    }
}
