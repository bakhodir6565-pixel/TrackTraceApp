package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOperatorRequest(
        @NotBlank String username,
        String fullName
) {}