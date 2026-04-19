package com.example.tracktrace.hardware.model;

import java.util.List;

public record CameraScanResult(
        boolean success,
        List<String> codes,
        String rawPayload,
        String message
) {}