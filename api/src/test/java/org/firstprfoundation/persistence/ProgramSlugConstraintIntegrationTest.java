package org.firstprfoundation.persistence;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProgramSlugConstraintIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createProgram_duplicateSlug_returns409() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "community-grants",
                                  "title": "Duplicate",
                                  "summary": "Should conflict",
                                  "bodyMd": "# Duplicate"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Program slug already exists: community-grants"));
    }
}
