package org.firstprfoundation.worker.events;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope(
        UUID eventId,
        String type,
        int version,
        Instant occurredAt,
        String aggregateType,
        UUID aggregateId,
        String actorSub,
        String correlationId,
        JsonNode payload) {
}
