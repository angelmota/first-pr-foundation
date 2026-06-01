package org.firstprfoundation;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.domain.OutboxEvent;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.service.ProgramService;
import org.firstprfoundation.support.OutboxAssertions;
import org.firstprfoundation.support.TestSeedIds;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OutboxIntegrationTest {

    @Autowired
    private ProgramService programService;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publishCreatesOutboxRowWithCatalogEnvelope() throws Exception {
        long before = outboxEventRepository.count();

        programService.publish(TestSeedIds.YOUTH_LEADERSHIP_PROGRAM);

        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);

        OutboxEvent event = outboxEventRepository.findUnpublished().getFirst();
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper, event, EventTypes.PROGRAM_PUBLISHED, "program");
        OutboxAssertions.assertRoutingKeyMatchesCatalog(objectMapper, event);
    }
}
