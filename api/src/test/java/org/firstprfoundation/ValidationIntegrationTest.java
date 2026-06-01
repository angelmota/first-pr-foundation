package org.firstprfoundation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ValidationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void invalidProgramCreateReturns400WithDetail() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_program_manager")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "Invalid Slug",
                                  "title": "",
                                  "summary": "x",
                                  "bodyMd": "x"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void invalidPresignUploadReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/admin/assets/presign-upload")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_program_manager")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filename": "hero.jpg",
                                  "contentType": "application/pdf"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }
}
