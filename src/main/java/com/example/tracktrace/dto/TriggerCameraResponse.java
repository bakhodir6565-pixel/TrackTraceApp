package com.example.tracktrace.dto;

import java.util.List;

public record TriggerCameraResponse(
        boolean complete,
        int attempts,
        List<String> boxCodes,
        String message
) {}