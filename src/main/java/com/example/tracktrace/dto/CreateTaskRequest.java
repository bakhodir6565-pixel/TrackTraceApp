package com.example.tracktrace.dto;

import com.example.tracktrace.enums.QuantityMode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTaskRequest(
        @NotNull Long orderId,
        @NotNull Long productId,
        @NotNull QuantityMode quantityMode,
        @NotNull @Positive Long plannedQuantity
) {}