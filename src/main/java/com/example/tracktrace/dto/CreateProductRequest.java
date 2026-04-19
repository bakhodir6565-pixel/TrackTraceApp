package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateProductRequest(
        @NotBlank String name,
        @NotBlank String gtin,
        @NotNull @Positive Integer unitsPerBox,
        @NotNull @Positive Integer boxesPerPallet,
        @NotNull @Positive Integer expiryDays
) {}