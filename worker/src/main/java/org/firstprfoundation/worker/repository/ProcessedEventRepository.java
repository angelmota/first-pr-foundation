package org.firstprfoundation.worker.repository;

import org.firstprfoundation.worker.domain.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, ProcessedEvent.ProcessedEventId> {
}
