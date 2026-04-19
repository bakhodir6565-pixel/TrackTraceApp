package com.example.tracktrace;

import com.example.tracktrace.config.AslProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(AslProperties.class)
public class TracktraceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TracktraceApplication.class, args);
    }
}