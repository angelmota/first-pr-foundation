package org.firstprfoundation.web.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditEventResponse(
        UUID id,
        UUID eventId,
        String actorSub,
        String action,
        String entityType,
        UUID entityId,
        Instant occurredAt) {
}
