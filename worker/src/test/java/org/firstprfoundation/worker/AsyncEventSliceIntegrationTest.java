package org.firstprfoundation.worker;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.firstprfoundation.worker.config.AppConfig;
import org.firstprfoundation.worker.config.FprWorkerProperties;
import org.firstprfoundation.worker.consumer.AuditConsumer;
import org.firstprfoundation.worker.consumer.NotificationConsumer;
import org.firstprfoundation.worker.consumer.RevalidateConsumer;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.repository.AuditEventRepository;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.firstprfoundation.worker.support.ConsumerTestSupport;
import org.firstprfoundation.worker.support.EventEnvelopeFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * End-to-end async slice within the worker: simulates a relayed publish envelope and
 * verifies audit persistence, email notification, and ISR revalidation in one flow.
 */
@DataJpaTest
@Import({IdempotencyService.class, AppConfig.class})
@ActiveProfiles("test")
class AsyncEventSliceIntegrationTest {

    private static final FprWorkerProperties PROPERTIES = new FprWorkerProperties(
            new FprWorkerProperties.Events("fpr.audit", "fpr.notifications", "fpr.revalidate"),
            new FprWorkerProperties.Notifications("publisher@fpr.demo"),
            new FprWorkerProperties.Revalidate("http://localhost:3000/api/revalidate", "fpr_dev_revalidate"));

    private MockWebServer mockWebServer;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Autowired
    private IdempotencyService idempotencyService;

    @Autowired
    private Clock clock;

    private JavaMailSender mailSender;
    private AuditConsumer auditConsumer;
    private NotificationConsumer notificationConsumer;
    private RevalidateConsumer revalidateConsumer;

    @BeforeEach
    void setUpConsumers() throws Exception {
        mailSender = mock(JavaMailSender.class);
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        mockWebServer.enqueue(new MockResponse().setResponseCode(204));

        FprWorkerProperties properties = new FprWorkerProperties(
                PROPERTIES.events(),
                PROPERTIES.notifications(),
                new FprWorkerProperties.Revalidate(
                        mockWebServer.url("/api/revalidate").toString(), "fpr_dev_revalidate"));

        auditConsumer = new AuditConsumer(
                ConsumerTestSupport.OBJECT_MAPPER,
                idempotencyService,
                auditEventRepository,
                clock);
        notificationConsumer = new NotificationConsumer(
                ConsumerTestSupport.OBJECT_MAPPER, idempotencyService, mailSender, properties);
        RestClient restClient = RestClient.builder().baseUrl(properties.revalidate().url()).build();
        revalidateConsumer = new RevalidateConsumer(
                ConsumerTestSupport.OBJECT_MAPPER, idempotencyService, restClient, properties);
    }

    @AfterEach
    void tearDown() throws Exception {
        mockWebServer.shutdown();
    }

    @Test
    void programPublishedMessage_runsAuditNotificationAndRevalidate() throws Exception {
        UUID aggregateId = UUID.randomUUID();
        EventEnvelope envelope = EventEnvelopeFactory.programPublished(
                aggregateId, "community-grants", "Community Grants Program");
        String body = ConsumerTestSupport.toJson(envelope);

        auditConsumer.consume(body);
        notificationConsumer.consume(body);
        revalidateConsumer.consume(body);

        var audit = auditEventRepository.findByEventId(envelope.eventId()).orElseThrow();
        assertThat(audit.getAction()).isEqualTo("PROGRAM_PUBLISHED");

        ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(mailCaptor.capture());
        assertThat(mailCaptor.getValue().getSubject()).contains("Community Grants Program");

        RecordedRequest revalidateRequest = mockWebServer.takeRequest();
        assertThat(revalidateRequest.getPath()).isEqualTo("/api/revalidate");
        assertThat(revalidateRequest.getBody().readUtf8()).contains("/programs/community-grants");
    }
}
