package org.firstprfoundation.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class PublicAnnouncementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listAnnouncements_ordersPinnedFirst() throws Exception {
        mockMvc.perform(get("/api/v1/public/announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].pinned").value(true))
                .andExpect(jsonPath("$[0].title").value("Spring Grant Cycle Opens March 1"));
    }

    @Test
    void listAnnouncements_excludesDrafts() throws Exception {
        mockMvc.perform(get("/api/v1/public/announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title").value(not(org.hamcrest.Matchers.hasItem("Draft: Summer Newsletter"))))
                .andExpect(jsonPath("$[*].status").value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("PUBLISHED"))));
    }
}
