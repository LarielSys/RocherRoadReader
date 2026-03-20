package com.daka.rocher.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "oracle.cloud")
@Configuration
@Data
public class OracleCloudConfig {
    private String tenancyId;
    private String userId;
    private String fingerprint;
    private String privateKeyPath;
    private String region;
    private String compartmentId;
    private String bucketName;
    private String namespace;
    private String localBasePath = "local-storage";
    private long chunkSize = 64 * 1024 * 1024;
    private int maxRetries = 3;
}