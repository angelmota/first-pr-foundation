package org.firstprfoundation.worker.consumer;

import org.firstprfoundation.worker.config.AppConfig;
import org.firstprfoundation.worker.config.FprWorkerProperties;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.firstprfoundation.worker.support.ConsumerTestSupport;
import org.firstprfoundation.worker.support.EventEnvelopeFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@DataJpaTest
@Import({IdempotencyService.class, AppConfig.class})
@ActiveProfiles("test")
class NotificationConsumerIntegrationTest {

    private static final FprWorkerProperties PROPERTIES = new FprWorkerProperties(
            new FprWorkerProperties.Events("fpr.audit", "fpr.notifications", "fpr.revalidate"),
            new FprWorkerProperties.Notifications("publisher@fpr.demo"),
            new FprWorkerProperties.Revalidate("http://localhost:3000/api/revalidate", "secret"));

    @Autowired
    private IdempotencyService idempotencyService;

    private JavaMailSender mailSender;
    private NotificationConsumer notificationConsumer;

    @BeforeEach
    void setUpConsumer() {
        mailSender = mock(JavaMailSender.class);
        notificationConsumer = new NotificationConsumer(
                ConsumerTestSupport.OBJECT_MAPPER, idempotencyService, mailSender, PROPERTIES);
    }

    @Test
    void consume_programPublished_sendsEmail() throws Exception {
        EventEnvelope envelope = EventEnvelopeFactory.programPublished(UUID.randomUUID());

        notificationConsumer.consume(ConsumerTestSupport.toJson(envelope));

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        assertThat(captor.getValue().getTo()).containsExactly("publisher@fpr.demo");
        assertThat(captor.getValue().getSubject()).contains("Community Grants Program");
        assertThat(captor.getValue().getText()).isEqualTo(envelope.type());
    }

    @Test
    void consume_duplicateDelivery_sendsEmailOnce() throws Exception {
        UUID eventId = UUID.randomUUID();
        EventEnvelope envelope = EventEnvelopeFactory.withEventId(
                EventEnvelopeFactory.announcementPublished(UUID.randomUUID(), "Spring grants"), eventId);
        String body = ConsumerTestSupport.toJson(envelope);

        notificationConsumer.consume(body);
        notificationConsumer.consume(body);

        verify(mailSender, times(1)).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));
        verifyNoMoreInteractions(mailSender);
    }
}
