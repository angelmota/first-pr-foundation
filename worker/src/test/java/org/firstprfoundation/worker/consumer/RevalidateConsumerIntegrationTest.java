package org.firstprfoundation.worker.consumer;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.firstprfoundation.worker.config.AppConfig;
import org.firstprfoundation.worker.config.FprWorkerProperties;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.firstprfoundation.worker.support.ConsumerTestSupport;
import org.firstprfoundation.worker.support.EventEnvelopeFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({IdempotencyService.class, AppConfig.class})
@ActiveProfiles("test")
class RevalidateConsumerIntegrationTest {

    private MockWebServer mockWebServer;

    @Autowired
    private IdempotencyService idempotencyService;

    private RevalidateConsumer revalidateConsumer;

    @BeforeEach
    void setUpConsumer() throws Exception {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        mockWebServer.enqueue(new MockResponse().setResponseCode(204));

        FprWorkerProperties properties = new FprWorkerProperties(
                new FprWorkerProperties.Events("fpr.audit", "fpr.notifications", "fpr.revalidate"),
                new FprWorkerProperties.Notifications("publisher@fpr.demo"),
                new FprWorkerProperties.Revalidate(
                        mockWebServer.url("/api/revalidate").toString(), "fpr_dev_revalidate"));

        RestClient restClient = RestClient.builder().baseUrl(properties.revalidate().url()).build();
        revalidateConsumer = new RevalidateConsumer(
                ConsumerTestSupport.OBJECT_MAPPER, idempotencyService, restClient, properties);
    }

    @AfterEach
    void tearDown() throws Exception {
        mockWebServer.shutdown();
    }

    @Test
    void consume_programPublished_postsRevalidatePaths() throws Exception {
        EventEnvelope envelope =
                EventEnvelopeFactory.programPublished(UUID.randomUUID(), "community-grants", "Community Grants");

        revalidateConsumer.consume(ConsumerTestSupport.toJson(envelope));

        RecordedRequest request = mockWebServer.takeRequest();
        assertThat(request.getMethod()).isEqualTo("POST");
        assertThat(request.getPath()).isEqualTo("/api/revalidate");
        assertThat(request.getHeader("X-Revalidate-Secret")).isEqualTo("fpr_dev_revalidate");
        assertThat(request.getBody().readUtf8())
                .contains("/programs")
                .contains("/programs/community-grants");
    }

    @Test
    void consume_malformedJson_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> revalidateConsumer.consume("{bad"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid event envelope");
    }
}
