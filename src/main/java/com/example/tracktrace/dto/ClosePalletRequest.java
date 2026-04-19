package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ClosePalletRequest(
        @NotEmpty List<String> boxCodes,
        boolean forceClose,
        Long palletStationId
) {}