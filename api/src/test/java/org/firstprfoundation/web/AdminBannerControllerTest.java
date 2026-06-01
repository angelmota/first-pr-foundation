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
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminBannerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listBanners_returnsSeedAndCustomEntries() throws Exception {
        mockMvc.perform(get("/api/v1/admin/banners").with(withRoles("comms_editor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].message")
                        .value(hasItem("Spring grant applications open March 1 — visit Programs to learn more.")));
    }

    @Test
    void createBanner_validRequest_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/admin/banners")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Controller banner message",
                                  "active": false,
                                  "startsAt": "2026-01-01T00:00:00Z",
                                  "endsAt": "2026-12-31T23:59:59Z"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Controller banner message"))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void updateBanner_knownId_returns200() throws Exception {
        mockMvc.perform(put("/api/v1/admin/banners/{id}", TestSeedIds.ACTIVE_BANNER)
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Updated banner copy",
                                  "active": true,
                                  "startsAt": "2026-01-01T00:00:00Z",
                                  "endsAt": "2026-12-31T23:59:59Z"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Updated banner copy"))
                .andExpect(jsonPath("$.active").value(true));
    }
}
