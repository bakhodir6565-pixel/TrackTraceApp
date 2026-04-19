package com.example.tracktrace.hardware.model;

public record PrintCommand(
        String labelType,
        String sscc,
        String gtin,
        Integer boxCount,
        String freeText,
        String rawZpl
) {}