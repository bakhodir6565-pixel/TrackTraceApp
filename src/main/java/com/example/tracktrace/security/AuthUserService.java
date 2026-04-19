package com.example.tracktrace.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthUserService {

    public record AuthUser(String username, String role) {}

    private final AuthUserProperties props;
    private final PasswordEncoder passwordEncoder;

    public AuthUserService(AuthUserProperties props, PasswordEncoder passwordEncoder) {
        this.props = props;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthUser authenticate(String username, String rawPassword) {
        var u = props.getUsers().stream()
                .filter(x -> username.equals(x.getUsername()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        boolean ok;
        if (u.getPasswordHash() != null && !u.getPasswordHash().isBlank()) {
            ok = passwordEncoder.matches(rawPassword, u.getPasswordHash());
        } else {
            ok = u.getPassword() != null && u.getPassword().equals(rawPassword);
        }

        if (!ok) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        return new AuthUser(u.getUsername(), u.getRole());
    }

    public AuthUser loadByUsername(String username) {
        var u = props.getUsers().stream()
                .filter(x -> username.equals(x.getUsername()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return new AuthUser(u.getUsername(), u.getRole());
    }
}