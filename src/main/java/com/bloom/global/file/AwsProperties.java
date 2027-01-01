package com.bloom.global.file;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aws")
public record AwsProperties(String region, String accessKey, String secretKey, S3 s3) {

    public record S3(String bucket) {
    }
}
