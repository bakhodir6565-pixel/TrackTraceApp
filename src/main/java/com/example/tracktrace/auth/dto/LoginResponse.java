package com.example.tracktrace.auth.dto;

public record LoginResponse(
        String accessToken,
        UserInfo user
) {
    public record UserInfo(
            String username,
            String role
    ) {}
}
