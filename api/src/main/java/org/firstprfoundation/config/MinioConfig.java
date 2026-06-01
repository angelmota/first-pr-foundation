package org.firstprfoundation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@Configuration
public class MinioConfig {

    @Bean
    S3Client s3Client(
            @Value("${fpr.minio.endpoint}") String endpoint,
            @Value("${fpr.minio.access-key}") String accessKey,
            @Value("${fpr.minio.secret-key}") String secretKey) {
        return S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .forcePathStyle(true)
                .build();
    }

    /** Uses a browser-reachable host so presigned PUT URLs work from the admin UI. */
    @Bean
    S3Presigner s3Presigner(
            @Value("${fpr.minio.presign-endpoint}") String presignEndpoint,
            @Value("${fpr.minio.access-key}") String accessKey,
            @Value("${fpr.minio.secret-key}") String secretKey) {
        return S3Presigner.builder()
                .endpointOverride(URI.create(presignEndpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }
}
