package org.firstprfoundation.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminFaqControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createFaq_validRequest_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/admin/faqs")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "question": "How do I contact support?",
                                  "answerMd": "Email support@fpr.demo.",
                                  "category": "General",
                                  "sortOrder": 10
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.question").value("How do I contact support?"))
                .andExpect(jsonPath("$.category").value("General"))
                .andExpect(jsonPath("$.sortOrder").value(10));
    }

    @Test
    void deleteFaq_asAdmin_returns204() throws Exception {
        var createResult = mockMvc.perform(post("/api/v1/admin/faqs")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "question": "Delete me?",
                                  "answerMd": "Temporary FAQ.",
                                  "category": "General",
                                  "sortOrder": 99
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String id = created.get("id").asText();

        mockMvc.perform(delete("/api/v1/admin/faqs/{id}", id).with(withRoles("admin")))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteFaq_asCommsEditor_returns403() throws Exception {
        mockMvc.perform(delete("/api/v1/admin/faqs/{id}", TestSeedIds.GENERAL_FAQ)
                        .with(withRoles("comms_editor")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }
}
