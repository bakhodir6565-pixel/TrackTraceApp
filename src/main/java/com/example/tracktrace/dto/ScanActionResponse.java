package com.example.tracktrace.dto;

import com.example.tracktrace.enums.BadScanReason;
import com.example.tracktrace.enums.ScanStatus;

public record ScanActionResponse(
        ScanStatus status,
        BadScanReason reason,
        String message,
        Integer goodUnitsInOpenBox,
        Integer requiredUnitsPerBox,
        Long taskId
) {}