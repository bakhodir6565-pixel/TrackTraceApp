package com.example.tracktrace.dto;

public record PalletCloseResponse(
        String sscc,
        int boxCount,
        Long taskId
) {}