package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RemoveUnitRequest(
        @NotNull Long operatorId,
        @NotNull Long stationId,
        @NotBlank String unitCode
) {}