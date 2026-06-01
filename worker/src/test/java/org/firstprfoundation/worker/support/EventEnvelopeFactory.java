package org.firstprfoundation.worker.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.events.EventTypes;

import java.time.Instant;
import java.util.UUID;

/** Consistent event envelopes for worker consumer tests. */
public final class EventEnvelopeFactory {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private EventEnvelopeFactory() {
    }

    public static EventEnvelope programPublished(UUID aggregateId) {
        return programPublished(aggregateId, "community-grants", "Community Grants Program");
    }

    public static EventEnvelope programPublished(UUID aggregateId, String slug, String title) {
        ObjectNode payload = MAPPER.createObjectNode();
        payload.put("slug", slug);
        payload.put("title", title);
        payload.put("status", "PUBLISHED");
        return envelope(EventTypes.PROGRAM_PUBLISHED, "program", aggregateId, payload);
    }

    public static EventEnvelope announcementPublished(UUID aggregateId, String title) {
        ObjectNode payload = MAPPER.createObjectNode();
        payload.put("title", title);
        payload.put("status", "PUBLISHED");
        return envelope(EventTypes.ANNOUNCEMENT_PUBLISHED, "announcement", aggregateId, payload);
    }

    public static EventEnvelope faqCreated(UUID aggregateId, String question, String category) {
        ObjectNode payload = MAPPER.createObjectNode();
        payload.put("question", question);
        payload.put("category", category);
        return envelope(EventTypes.FAQ_CREATED, "faq", aggregateId, payload);
    }

    public static EventEnvelope withEventId(EventEnvelope source, UUID eventId) {
        return new EventEnvelope(
                eventId,
                source.type(),
                source.version(),
                source.occurredAt(),
                source.aggregateType(),
                source.aggregateId(),
                source.actorSub(),
                source.correlationId(),
                source.payload());
    }

    public static EventEnvelope unknownType(UUID aggregateId) {
        return envelope("content.unknown.event", "unknown", aggregateId, MAPPER.createObjectNode());
    }

    private static EventEnvelope envelope(
            String type, String aggregateType, UUID aggregateId, ObjectNode payload) {
        return new EventEnvelope(
                UUID.randomUUID(),
                type,
                1,
                Instant.parse("2026-03-01T12:00:00Z"),
                aggregateType,
                aggregateId,
                "test-subject",
                "test-correlation-id",
                payload);
    }
}
