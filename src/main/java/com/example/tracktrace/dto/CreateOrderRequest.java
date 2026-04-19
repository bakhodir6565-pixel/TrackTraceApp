package com.example.tracktrace.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank String orderNumber,
        @NotEmpty List<@Valid OrderItem> items
) {
    public record OrderItem(
            @NotNull Long productId,
            @NotNull @Positive Long quantityUnits
    ) {}
}