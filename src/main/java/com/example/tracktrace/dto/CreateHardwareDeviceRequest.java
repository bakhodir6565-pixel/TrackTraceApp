package com.example.tracktrace.dto;

import com.example.tracktrace.enums.DeviceType;
import com.example.tracktrace.enums.DriverType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateHardwareDeviceRequest(
        @NotBlank String name,
        @NotNull DeviceType deviceType,
        @NotNull DriverType driverType,
        String baseUrl,
        String host,
        Integer port,
        String username,
        String password,
        String token,
        String settingsJson,
        boolean active
) {}