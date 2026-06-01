package org.firstprfoundation.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "/sql/audit-events.sql")
class AuditQueryServiceTest {

    @Autowired
    private AuditQueryService auditQueryService;

    @Test
    void list_sortsByOccurredAtDesc() {
        var page = auditQueryService.list(PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(2);
        assertThat(page.getContent())
                .extracting(event -> event.action())
                .containsExactly("PROGRAM_PUBLISHED", "PROGRAM_CREATED");
    }

    @Test
    void list_supportsPagination() {
        var page = auditQueryService.list(PageRequest.of(0, 1));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(2);
        assertThat(page.getTotalPages()).isGreaterThanOrEqualTo(2);
    }
}
