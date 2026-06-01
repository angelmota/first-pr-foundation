package org.firstprfoundation.service;

import org.firstprfoundation.web.dto.PresignUploadRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URL;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class AssetServiceTest {

    @Autowired
    private AssetService assetService;

    @MockBean
    private S3Presigner presigner;

    @Test
    void presignUpload_returnsAssetKeyAndUrls() throws Exception {
        PresignedPutObjectRequest presigned = mock(PresignedPutObjectRequest.class);
        when(presigned.url()).thenReturn(new URL("http://localhost:9000/fpr-assets/programs/upload.jpg"));
        when(presigner.presignPutObject(any(PutObjectPresignRequest.class))).thenReturn(presigned);

        var response = assetService.presignUpload(new PresignUploadRequest("hero.jpg", "image/jpeg"));

        assertThat(response.assetKey()).startsWith("programs/");
        assertThat(response.assetKey()).endsWith("-hero.jpg");
        assertThat(response.uploadUrl()).contains("localhost:9000");
        assertThat(response.publicUrl()).contains(response.assetKey());
    }
}
