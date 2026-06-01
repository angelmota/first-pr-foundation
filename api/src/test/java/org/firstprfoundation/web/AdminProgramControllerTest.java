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

import java.util.UUID;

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
class AdminProgramControllerTest {

    private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-4000-8000-000000000099");

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listPrograms_includesDraftAndPublished() throws Exception {
        mockMvc.perform(get("/api/v1/admin/programs").with(withRoles("program_manager")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].slug").value(hasItem("youth-leadership")))
                .andExpect(jsonPath("$[*].slug").value(hasItem("community-grants")));
    }

    @Test
    void createProgram_validRequest_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "controller-test-program",
                                  "title": "Controller Test",
                                  "summary": "Created via MockMvc",
                                  "bodyMd": "# Body"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("controller-test-program"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void createProgram_invalidSlug_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "Invalid Slug",
                                  "title": "Bad",
                                  "summary": "x",
                                  "bodyMd": "x"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void updateProgram_knownId_returns200() throws Exception {
        mockMvc.perform(put("/api/v1/admin/programs/{id}", TestSeedIds.YOUTH_LEADERSHIP_PROGRAM)
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated Youth Leadership",
                                  "summary": "Updated summary",
                                  "bodyMd": "## Updated body"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Youth Leadership"))
                .andExpect(jsonPath("$.bodyMd").value("## Updated body"));
    }

    @Test
    void updateProgram_unknownId_returns404() throws Exception {
        mockMvc.perform(put("/api/v1/admin/programs/{id}", UNKNOWN_ID)
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Missing",
                                  "summary": "Missing",
                                  "bodyMd": "# Missing"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Program not found: " + UNKNOWN_ID));
    }

    @Test
    void publishProgram_draftId_returns200() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs/{id}/publish", TestSeedIds.YOUTH_LEADERSHIP_PROGRAM)
                        .with(withRoles("publisher")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.publishedAt").exists());
    }

    @Test
    void attachHero_knownProgram_persistsAssetKey() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs/{id}/hero", TestSeedIds.YOUTH_LEADERSHIP_PROGRAM)
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetKey": "programs/controller-hero.jpg"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.heroAssetKey").value("programs/controller-hero.jpg"));
    }
}
