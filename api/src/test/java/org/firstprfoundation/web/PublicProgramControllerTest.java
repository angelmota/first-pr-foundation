package org.firstprfoundation.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class PublicProgramControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listPrograms_returnsOnlyPublished() throws Exception {
        mockMvc.perform(get("/api/v1/public/programs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[*].status").value(everyItem(org.hamcrest.Matchers.is("PUBLISHED"))))
                .andExpect(jsonPath("$[*].slug").value(not(hasItem("youth-leadership"))));
    }

    @Test
    void getProgramBySlug_publishedSlug_returnsDetail() throws Exception {
        mockMvc.perform(get("/api/v1/public/programs/community-grants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("community-grants"))
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.bodyMd").exists());
    }

    @Test
    void getProgramBySlug_draftSlug_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/programs/youth-leadership"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Program not found: youth-leadership"));
    }
}
