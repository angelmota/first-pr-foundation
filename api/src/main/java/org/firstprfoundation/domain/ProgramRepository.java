package org.firstprfoundation.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProgramRepository extends JpaRepository<Program, UUID> {

    Optional<Program> findBySlug(String slug);

    @Query("""
            SELECT p FROM Program p
            WHERE p.status = :status
              AND p.publishedAt IS NOT NULL
              AND p.publishedAt <= :asOf
            ORDER BY p.publishedAt DESC
            """)
    List<Program> findPublished(@Param("status") ProgramStatus status, @Param("asOf") Instant asOf);

    @Query("""
            SELECT p FROM Program p
            WHERE p.slug = :slug
              AND p.status = :status
              AND p.publishedAt IS NOT NULL
              AND p.publishedAt <= :asOf
            """)
    Optional<Program> findPublishedBySlug(
            @Param("slug") String slug,
            @Param("status") ProgramStatus status,
            @Param("asOf") Instant asOf);
}
