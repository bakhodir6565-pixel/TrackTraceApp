package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotNull;

public record CreateStationHardwareBindingRequest(
        @NotNull Long stationId,
        Long scannerDeviceId,
        Long cameraDeviceId,
        Long printerDeviceId
) {}