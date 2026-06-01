package org.firstprfoundation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.support.TestSeedIds;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URL;

import static org.firstprfoundation.support.JwtTestSupport.withRoles;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RbacIntegrationTest {

    private static final String YOUTH_LEADERSHIP_ID = TestSeedIds.YOUTH_LEADERSHIP_PROGRAM.toString();
    private static final String DRAFT_ANNOUNCEMENT_ID = TestSeedIds.DRAFT_SUMMER_ANNOUNCEMENT.toString();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private S3Presigner presigner;

    // --- program_manager ---

    @Test
    void programManagerCanListPrograms() throws Exception {
        mockMvc.perform(get("/api/v1/admin/programs").with(withRoles("program_manager")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void programManagerCanCreateProgram() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(programCreateJson("rbac-test-program")))
                .andExpect(status().isCreated());
    }

    @Test
    void programManagerCannotAccessAnnouncements() throws Exception {
        mockMvc.perform(get("/api/v1/admin/announcements").with(withRoles("program_manager")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void programManagerCannotAccessFaqs() throws Exception {
        mockMvc.perform(get("/api/v1/admin/faqs").with(withRoles("program_manager")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void programManagerCannotAccessBanners() throws Exception {
        mockMvc.perform(get("/api/v1/admin/banners").with(withRoles("program_manager")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void programManagerWithoutPublisherCannotPublishProgram() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs/{id}/publish", YOUTH_LEADERSHIP_ID)
                        .with(withRoles("program_manager")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void programManagerWithoutPublisherCannotPublishAnnouncement() throws Exception {
        mockMvc.perform(post("/api/v1/admin/announcements/{id}/publish", DRAFT_ANNOUNCEMENT_ID)
                        .with(withRoles("program_manager")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    // --- comms_editor ---

    @Test
    void commsEditorCanListAnnouncements() throws Exception {
        mockMvc.perform(get("/api/v1/admin/announcements").with(withRoles("comms_editor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void commsEditorCanCreateAnnouncement() throws Exception {
        mockMvc.perform(post("/api/v1/admin/announcements")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "RBAC announcement",
                                  "bodyMd": "## Body",
                                  "pinned": false
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void commsEditorCanListFaqs() throws Exception {
        mockMvc.perform(get("/api/v1/admin/faqs").with(withRoles("comms_editor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void commsEditorCanCreateFaq() throws Exception {
        mockMvc.perform(post("/api/v1/admin/faqs")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "question": "RBAC FAQ?",
                                  "answerMd": "Answer.",
                                  "category": "General",
                                  "sortOrder": 50
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void commsEditorCanListBanners() throws Exception {
        mockMvc.perform(get("/api/v1/admin/banners").with(withRoles("comms_editor")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void commsEditorCanCreateBanner() throws Exception {
        mockMvc.perform(post("/api/v1/admin/banners")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "RBAC banner",
                                  "active": false,
                                  "startsAt": "2026-01-01T00:00:00Z",
                                  "endsAt": "2026-12-31T23:59:59Z"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void commsEditorCannotCreateProgram() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(programCreateJson("blocked-program")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void commsEditorCannotPresignUpload() throws Exception {
        mockMvc.perform(post("/api/v1/admin/assets/presign-upload")
                        .with(withRoles("comms_editor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filename": "hero.jpg",
                                  "contentType": "image/jpeg"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void commsEditorCannotDeleteFaq() throws Exception {
        mockMvc.perform(delete("/api/v1/admin/faqs/{id}", TestSeedIds.GENERAL_FAQ)
                        .with(withRoles("comms_editor")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    // --- publisher ---

    @Test
    void publisherCanPublishProgram() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs/{id}/publish", YOUTH_LEADERSHIP_ID)
                        .with(withRoles("publisher")))
                .andExpect(status().isOk());
    }

    @Test
    void publisherCanPublishAnnouncement() throws Exception {
        mockMvc.perform(post("/api/v1/admin/announcements/{id}/publish", DRAFT_ANNOUNCEMENT_ID)
                        .with(withRoles("publisher")))
                .andExpect(status().isOk());
    }

    @Test
    void publisherCannotCreateProgram() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .with(withRoles("publisher"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(programCreateJson("publisher-blocked")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void publisherCannotUpdateProgram() throws Exception {
        mockMvc.perform(put("/api/v1/admin/programs/{id}", YOUTH_LEADERSHIP_ID)
                        .with(withRoles("publisher"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Blocked update",
                                  "summary": "Blocked",
                                  "bodyMd": "# Blocked"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void publisherCannotCreateAnnouncement() throws Exception {
        mockMvc.perform(post("/api/v1/admin/announcements")
                        .with(withRoles("publisher"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Blocked",
                                  "bodyMd": "## Blocked",
                                  "pinned": false
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    // --- admin ---

    @Test
    void adminCanReadAuditEvents() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events").with(withRoles("admin")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanListPrograms() throws Exception {
        mockMvc.perform(get("/api/v1/admin/programs").with(withRoles("admin")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanListAnnouncements() throws Exception {
        mockMvc.perform(get("/api/v1/admin/announcements").with(withRoles("admin")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanListFaqs() throws Exception {
        mockMvc.perform(get("/api/v1/admin/faqs").with(withRoles("admin")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanListBanners() throws Exception {
        mockMvc.perform(get("/api/v1/admin/banners").with(withRoles("admin")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanPresignUpload() throws Exception {
        PresignedPutObjectRequest presigned = mock(PresignedPutObjectRequest.class);
        when(presigned.url()).thenReturn(new URL("http://localhost:9000/fpr-assets/programs/upload.jpg"));
        when(presigner.presignPutObject(any(PutObjectPresignRequest.class))).thenReturn(presigned);

        mockMvc.perform(post("/api/v1/admin/assets/presign-upload")
                        .with(withRoles("admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filename": "hero.jpg",
                                  "contentType": "image/jpeg"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetKey").exists());
    }

    @Test
    void adminCanDeleteFaq() throws Exception {
        var createResult = mockMvc.perform(post("/api/v1/admin/faqs")
                        .with(withRoles("admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "question": "Delete via RBAC?",
                                  "answerMd": "Temporary.",
                                  "category": "General",
                                  "sortOrder": 88
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());

        mockMvc.perform(delete("/api/v1/admin/faqs/{id}", created.get("id").asText())
                        .with(withRoles("admin")))
                .andExpect(status().isNoContent());
    }

    @Test
    void nonAdminCannotReadAuditEvents() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events").with(withRoles("publisher")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    // --- unauthenticated ---

    @Test
    void unauthenticatedCannotListPrograms() throws Exception {
        mockMvc.perform(get("/api/v1/admin/programs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedCannotCreateProgram() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(programCreateJson("unauthenticated")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedCannotListAnnouncements() throws Exception {
        mockMvc.perform(get("/api/v1/admin/announcements"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedCannotListAuditEvents() throws Exception {
        mockMvc.perform(get("/api/v1/admin/audit-events"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedCannotPresignUpload() throws Exception {
        mockMvc.perform(post("/api/v1/admin/assets/presign-upload")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filename": "hero.jpg",
                                  "contentType": "image/jpeg"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    private static String programCreateJson(String slug) {
        return """
                {
                  "slug": "%s",
                  "title": "RBAC Test",
                  "summary": "Allowed",
                  "bodyMd": "# Allowed"
                }
                """.formatted(slug);
    }
}
