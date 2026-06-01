package org.firstprfoundation.worker.service;

import org.firstprfoundation.worker.domain.ProcessedEvent;
import org.firstprfoundation.worker.repository.ProcessedEventRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

@Service
public class IdempotencyService {

    public static final String CONSUMER_AUDIT = "audit";
    public static final String CONSUMER_NOTIFICATIONS = "notifications";
    public static final String CONSUMER_REVALIDATE = "revalidate";

    private final ProcessedEventRepository processedEventRepository;
    private final Clock clock;

    public IdempotencyService(ProcessedEventRepository processedEventRepository, Clock clock) {
        this.processedEventRepository = processedEventRepository;
        this.clock = clock;
    }

    @Transactional
    public void processOnce(UUID eventId, String consumerName, Consumer<UUID> handler) {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(consumerName, "consumerName");
        ProcessedEvent.ProcessedEventId id = new ProcessedEvent.ProcessedEventId(eventId, consumerName);
        if (processedEventRepository.existsById(id)) {
            return;
        }
        handler.accept(eventId);
        try {
            processedEventRepository.save(new ProcessedEvent(eventId, consumerName, Instant.now(clock)));
        } catch (DataIntegrityViolationException ex) {
            // Another thread claimed the same event id for this consumer.
        }
    }
}
