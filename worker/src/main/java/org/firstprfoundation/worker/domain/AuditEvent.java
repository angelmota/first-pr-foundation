package org.firstprfoundation.worker.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_events")
public class AuditEvent {

    @Id
    private UUID id;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "actor_sub")
    private String actorSub;

    @Column(nullable = false, length = 120)
    private String action;

    @Column(name = "entity_type", nullable = false, length = 64)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private UUID entityId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AuditEvent() {
    }

    public static AuditEvent create(
            UUID eventId,
            String actorSub,
            String action,
            String entityType,
            UUID entityId,
            Instant occurredAt,
            Instant createdAt) {
        AuditEvent auditEvent = new AuditEvent();
        auditEvent.id = UUID.randomUUID();
        auditEvent.eventId = eventId;
        auditEvent.actorSub = actorSub;
        auditEvent.action = action;
        auditEvent.entityType = entityType;
        auditEvent.entityId = entityId;
        auditEvent.occurredAt = occurredAt;
        auditEvent.createdAt = createdAt;
        return auditEvent;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getActorSub() {
        return actorSub;
    }

    public String getAction() {
        return action;
    }

    public String getEntityType() {
        return entityType;
    }
}
