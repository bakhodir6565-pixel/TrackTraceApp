package com.example.tracktrace.hardware.model;

import java.util.List;

public record CameraCommand(
        int expectedCount,
        int timeoutMs,
        List<String> fallbackCodes
) {}