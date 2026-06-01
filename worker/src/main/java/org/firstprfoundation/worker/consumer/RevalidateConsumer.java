package org.firstprfoundation.worker.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.worker.config.FprWorkerProperties;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.firstprfoundation.worker.service.RevalidatePathResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class RevalidateConsumer {

    private static final Logger log = LoggerFactory.getLogger(RevalidateConsumer.class);

    private final ObjectMapper objectMapper;
    private final IdempotencyService idempotencyService;
    private final RestClient revalidateRestClient;
    private final FprWorkerProperties properties;

    public RevalidateConsumer(
            ObjectMapper objectMapper,
            IdempotencyService idempotencyService,
            RestClient revalidateRestClient,
            FprWorkerProperties properties) {
        this.objectMapper = objectMapper;
        this.idempotencyService = idempotencyService;
        this.revalidateRestClient = revalidateRestClient;
        this.properties = properties;
    }

    @RabbitListener(queues = "${fpr.events.revalidate-queue}")
    public void consume(String body) {
        EventEnvelope envelope = parseEnvelope(body);
        idempotencyService.processOnce(
                envelope.eventId(),
                IdempotencyService.CONSUMER_REVALIDATE,
                ignored -> triggerRevalidation(envelope));
    }

    private void triggerRevalidation(EventEnvelope envelope) {
        List<String> paths = RevalidatePathResolver.resolvePaths(envelope);
        RevalidateRequest request = new RevalidateRequest(paths);

        revalidateRestClient
                .post()
                .header("X-Revalidate-Secret", properties.revalidate().secret())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();

        log.info("Revalidated paths {} for {} ({})", paths, envelope.type(), envelope.eventId());
    }

    private EventEnvelope parseEnvelope(String body) {
        try {
            return objectMapper.readValue(body, EventEnvelope.class);
        } catch (Exception ex) {
            log.error("Failed to parse revalidate message: {}", ex.getMessage());
            throw new IllegalArgumentException("Invalid event envelope", ex);
        }
    }

    private record RevalidateRequest(List<String> paths) {
    }
}
