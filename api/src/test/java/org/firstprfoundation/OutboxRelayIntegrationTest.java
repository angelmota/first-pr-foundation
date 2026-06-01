package org.firstprfoundation;

import org.firstprfoundation.config.FprEventProperties;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.service.OutboxRelay;
import org.firstprfoundation.service.ProgramService;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OutboxRelayIntegrationTest {

    private static final FprEventProperties EVENT_PROPERTIES = new FprEventProperties(
            "fpr.events",
            "fpr.audit",
            "fpr.notifications",
            "fpr.revalidate",
            "fpr.dlx",
            "fpr.dlq");

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ProgramService programService;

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
    void relay_publishesUnpublishedRowsAndMarksPublished() {
        programService.publish(TestSeedIds.YOUTH_LEADERSHIP_PROGRAM);
        assertThat(outboxEventRepository.findUnpublished()).hasSize(1);

        outboxRelay.publishPendingEvents();

        verify(rabbitTemplate)
                .convertAndSend(
                        eq(EVENT_PROPERTIES.exchange()),
                        eq(EventTypes.PROGRAM_PUBLISHED),
                        anyString());
        assertThat(outboxEventRepository.findUnpublished()).isEmpty();
    }

    @Test
    void relay_idempotentSecondPass_doesNotRepublish() {
        programService.publish(TestSeedIds.YOUTH_LEADERSHIP_PROGRAM);

        outboxRelay.publishPendingEvents();
        outboxRelay.publishPendingEvents();

        verify(rabbitTemplate, times(1))
                .convertAndSend(
                        eq(EVENT_PROPERTIES.exchange()),
                        eq(EventTypes.PROGRAM_PUBLISHED),
                        anyString());
    }
}
