package org.firstprfoundation.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface BannerRepository extends JpaRepository<Banner, UUID> {

    @Query("""
            SELECT b FROM Banner b
            WHERE b.active = TRUE
              AND b.startsAt <= :asOf
              AND b.endsAt >= :asOf
            ORDER BY b.updatedAt DESC
            """)
    Optional<Banner> findActive(@Param("asOf") Instant asOf);
}
