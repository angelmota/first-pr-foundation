package org.firstprfoundation.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.firstprfoundation.support.JwtTestSupport.withRoles;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "/sql/audit-events.sql")
class AdminAuditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listAuditEvents_asAdmin_returnsPaginatedResults() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events")
                        .param("page", "0")
                        .param("size", "1")
                        .with(withRoles("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void listAuditEvents_defaultPageSize_returnsSortedContent() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events").with(withRoles("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].action").value("PROGRAM_PUBLISHED"))
                .andExpect(jsonPath("$.content[1].action").value("PROGRAM_CREATED"));
    }

    @Test
    void listAuditEvents_asPublisher_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events").with(withRoles("publisher")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void listAuditEvents_pageBeyondLast_returnsEmptyContent() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events")
                        .param("page", "99")
                        .param("size", "20")
                        .with(withRoles("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.number").value(99))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void listAuditEvents_secondPage_returnsRemainingItem() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events")
                        .param("page", "1")
                        .param("size", "1")
                        .with(withRoles("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].action").value("PROGRAM_CREATED"))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.totalPages").value(2));
    }
}
