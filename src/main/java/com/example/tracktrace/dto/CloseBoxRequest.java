package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CloseBoxRequest(
        @NotNull Long operatorId,
        @NotNull Long stationId,
        @NotBlank String rawBoxCode,
        boolean allowPartial
) {}