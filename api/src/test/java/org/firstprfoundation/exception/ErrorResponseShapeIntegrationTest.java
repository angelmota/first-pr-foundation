package org.firstprfoundation.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.firstprfoundation.support.JwtTestSupport.withRoles;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RFC 9457 {@link org.springframework.http.ProblemDetail} shape is consistent across error statuses.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ErrorResponseShapeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedAdminRequest_returns401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/admin/programs"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").value("Authentication required"));
    }

    @Test
    void forbiddenRole_returns403ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events").with(withRoles("publisher")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void missingPublicProgram_returns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/public/programs/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").isString());
    }

    @Test
    void duplicateProgramSlug_returns409ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "community-grants",
                                  "title": "Duplicate",
                                  "summary": "Summary",
                                  "bodyMd": "Body"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").isString());
    }

    @Test
    void invalidProgramDto_returns400ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "INVALID SLUG",
                                  "title": "",
                                  "summary": "",
                                  "bodyMd": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").isString());
    }

    @Test
    void invalidBannerDates_returns400ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/admin/banners")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Invalid window",
                                  "active": true,
                                  "startsAt": "2026-12-01T00:00:00Z",
                                  "endsAt": "2026-01-01T00:00:00Z"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").value("Banner end date must be on or after the start date"));
    }
}
