package org.firstprfoundation.web;

import org.firstprfoundation.support.TestSeedIds;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.firstprfoundation.support.JwtTestSupport.withRoles;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminAnnouncementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAnnouncement_validRequest_returnsDraft() throws Exception {
        mockMvc.perform(post("/api/v1/admin/announcements")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Controller announcement",
                                  "bodyMd": "## Draft content",
                                  "pinned": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Controller announcement"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.pinned").value(true));
    }

    @Test
    void updateAnnouncement_knownId_returns200() throws Exception {
        mockMvc.perform(put("/api/v1/admin/announcements/{id}", TestSeedIds.SPRING_GRANT_ANNOUNCEMENT)
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Spring Grant Cycle Opens March 1",
                                  "bodyMd": "## Updated via controller",
                                  "pinned": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bodyMd").value("## Updated via controller"))
                .andExpect(jsonPath("$.pinned").value(false));
    }

    @Test
    void publishAnnouncement_draftId_returnsPublished() throws Exception {
        mockMvc.perform(post("/api/v1/admin/announcements/{id}/publish", TestSeedIds.DRAFT_SUMMER_ANNOUNCEMENT)
                        .with(withRoles("publisher")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.publishedAt").exists());
    }
}
