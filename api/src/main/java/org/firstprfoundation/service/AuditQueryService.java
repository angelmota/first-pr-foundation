package org.firstprfoundation.service;

import org.firstprfoundation.domain.AuditEvent;
import org.firstprfoundation.domain.AuditEventRepository;
import org.firstprfoundation.web.dto.AuditEventResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditQueryService {

    private final AuditEventRepository auditEventRepository;

    public AuditQueryService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional(readOnly = true)
    public Page<AuditEventResponse> list(Pageable pageable) {
        return auditEventRepository.findAllByOrderByOccurredAtDesc(pageable).map(this::toResponse);
    }

    private AuditEventResponse toResponse(AuditEvent event) {
        return new AuditEventResponse(
                event.getId(),
                event.getEventId(),
                event.getActorSub(),
                event.getAction(),
                event.getEntityType(),
                event.getEntityId(),
                event.getOccurredAt());
    }
}
