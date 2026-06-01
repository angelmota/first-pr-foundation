package org.firstprfoundation.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PublicEndpointsSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicPrograms_withoutAuth_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/public/programs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void publicAnnouncements_withoutAuth_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/public/announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void publicFaqs_withoutAuth_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/public/faqs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void publicActiveBanner_withoutAuth_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/public/banners/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void adminPrograms_withoutAuth_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "blocked",
                                  "title": "Blocked",
                                  "summary": "x",
                                  "bodyMd": "x"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }
}
