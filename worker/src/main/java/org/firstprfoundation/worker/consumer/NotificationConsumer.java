package org.firstprfoundation.worker.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.worker.config.FprWorkerProperties;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    private final ObjectMapper objectMapper;
    private final IdempotencyService idempotencyService;
    private final JavaMailSender mailSender;
    private final FprWorkerProperties properties;

    public NotificationConsumer(
            ObjectMapper objectMapper,
            IdempotencyService idempotencyService,
            JavaMailSender mailSender,
            FprWorkerProperties properties) {
        this.objectMapper = objectMapper;
        this.idempotencyService = idempotencyService;
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @RabbitListener(queues = "${fpr.events.notifications-queue}")
    public void consume(String body) {
        EventEnvelope envelope = parseEnvelope(body);
        idempotencyService.processOnce(
                envelope.eventId(),
                IdempotencyService.CONSUMER_NOTIFICATIONS,
                ignored -> sendNotification(envelope));
    }

    private void sendNotification(EventEnvelope envelope) {
        String title = extractTitle(envelope);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(properties.notifications().recipient());
        message.setSubject("Published: " + title);
        message.setText(envelope.type());
        mailSender.send(message);
        log.info("Sent publish notification for {} ({})", title, envelope.eventId());
    }

    private String extractTitle(EventEnvelope envelope) {
        if (envelope.payload() != null && envelope.payload().hasNonNull("title")) {
            return envelope.payload().get("title").asText();
        }
        return envelope.aggregateType();
    }

    private EventEnvelope parseEnvelope(String body) {
        try {
            return objectMapper.readValue(body, EventEnvelope.class);
        } catch (Exception ex) {
            log.error("Failed to parse notification message: {}", ex.getMessage());
            throw new IllegalArgumentException("Invalid event envelope", ex);
        }
    }
}
