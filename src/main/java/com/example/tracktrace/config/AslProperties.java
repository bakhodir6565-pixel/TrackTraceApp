package com.example.tracktrace.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.asl")
public class AslProperties {
    private boolean enabled = true;
    private String url;
    private String token;
    private int maxRetries = 10;
    private int retryBaseSeconds = 30;
    private int batchSize = 20;
    private long schedulerDelayMs = 10000;
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 10000;
}