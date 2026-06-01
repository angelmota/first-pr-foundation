package org.firstprfoundation.web;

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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.startsWith;
import static org.firstprfoundation.support.JwtTestSupport.withRoles;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminAssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private S3Presigner presigner;

    @Test
    void presignUpload_validRequest_returnsAssetKeyAndUrls() throws Exception {
        PresignedPutObjectRequest presigned = mock(PresignedPutObjectRequest.class);
        when(presigned.url()).thenReturn(new URL("http://localhost:9000/fpr-assets/programs/upload.jpg"));
        when(presigner.presignPutObject(any(PutObjectPresignRequest.class))).thenReturn(presigned);

        mockMvc.perform(post("/api/v1/admin/assets/presign-upload")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filename": "hero.jpg",
                                  "contentType": "image/jpeg"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetKey").value(startsWith("programs/")))
                .andExpect(jsonPath("$.uploadUrl").value(containsString("localhost:9000")))
                .andExpect(jsonPath("$.publicUrl").exists());
    }

    @Test
    void attachHero_viaProgramEndpoint_persistsAssetKey() throws Exception {
        mockMvc.perform(post("/api/v1/admin/programs/{id}/hero", "a1000000-0000-4000-8000-000000000003")
                        .with(withRoles("program_manager"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetKey": "programs/presigned-hero.jpg"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.heroAssetKey").value("programs/presigned-hero.jpg"));
    }
}
