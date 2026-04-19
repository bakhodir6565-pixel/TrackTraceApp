package com.example.tracktrace.hardware.model;

public record PrintResult(
        boolean success,
        String message,
        String jobId
) {}