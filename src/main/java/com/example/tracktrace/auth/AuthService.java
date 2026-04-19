package com.example.tracktrace.auth;

import com.example.tracktrace.auth.dto.LoginRequest;
import com.example.tracktrace.auth.dto.LoginResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class AuthService {

    private final AuthProperties authProperties;

    public AuthService(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public LoginResponse login(LoginRequest req) {
        if (req == null || req.username() == null || req.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and password are required");
        }

        var matched = authProperties.getUsers().stream()
                .filter(u -> req.username().equals(u.getUsername()) && req.password().equals(u.getPassword()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String raw = matched.getUsername() + ":" + matched.getRole() + ":" + System.currentTimeMillis();
        String token = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));

        return new LoginResponse(
                token,
                new LoginResponse.UserInfo(matched.getUsername(), matched.getRole())
        );
    }
}