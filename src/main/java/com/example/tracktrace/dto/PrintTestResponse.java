package com.example.tracktrace.dto;

public record PrintTestResponse(
        boolean success,
        String message,
        String jobId
) {}