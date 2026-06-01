package org.firstprfoundation.service;

import org.firstprfoundation.web.dto.PresignUploadRequest;
import org.firstprfoundation.web.dto.PresignUploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.UUID;

@Service
public class AssetService {

    private final S3Presigner presigner;
    private final String bucket;
    private final String publicBaseUrl;

    public AssetService(
            S3Presigner presigner,
            @Value("${fpr.minio.bucket}") String bucket,
            @Value("${fpr.minio.public-base-url}") String publicBaseUrl) {
        this.presigner = presigner;
        this.bucket = bucket;
        this.publicBaseUrl = publicBaseUrl;
    }

    public PresignUploadResponse presignUpload(PresignUploadRequest request) {
        String assetKey = "programs/" + UUID.randomUUID() + "-" + request.filename();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(assetKey)
                .contentType(request.contentType())
                .build();

        String uploadUrl = presigner.presignPutObject(PutObjectPresignRequest.builder()
                        .putObjectRequest(putObjectRequest)
                        .signatureDuration(Duration.ofMinutes(15))
                        .build())
                .url()
                .toString();

        return new PresignUploadResponse(assetKey, uploadUrl, publicBaseUrl + "/" + assetKey);
    }
}
