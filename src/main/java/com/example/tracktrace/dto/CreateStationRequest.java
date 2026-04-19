package com.example.tracktrace.dto;

import com.example.tracktrace.enums.StationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateStationRequest(
        @NotBlank String name,
        @NotNull StationType type
) {}