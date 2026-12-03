package com.chjcfcaloc2020.lostfound.media.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
        String endpoint,          // để trống = AWS S3 mặc định
        String publicEndpoint,    // host mà trình duyệt truy cập được; mặc định = endpoint
        @NotBlank String region,
        @NotBlank String accessKey,
        @NotBlank String secretKey,
        @NotBlank String bucket,
        boolean pathStyleAccess,
        boolean initBucket,        // chỉ bật ở local
        @NotNull Duration presignedUrlTtl
) {
    @Override
    public String toString() {
        return "StorageProperties[endpoint=" + endpoint + ", region=" + region
                + ", bucket=" + bucket + ", pathStyleAccess=" + pathStyleAccess + "]";
    }
}