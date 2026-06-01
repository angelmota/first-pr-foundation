package org.firstprfoundation.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AnnouncementRepository extends JpaRepository<Announcement, UUID> {

    @Query("""
            SELECT a FROM Announcement a
            WHERE a.status = :status
              AND a.publishedAt IS NOT NULL
              AND a.publishedAt <= :asOf
            ORDER BY a.pinned DESC, a.publishedAt DESC
            """)
    List<Announcement> findPublished(@Param("status") ProgramStatus status, @Param("asOf") Instant asOf);
}
