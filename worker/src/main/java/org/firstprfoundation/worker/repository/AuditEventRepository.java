package org.firstprfoundation.worker.repository;

import org.firstprfoundation.worker.domain.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {

    Optional<AuditEvent> findByEventId(UUID eventId);
}
