package com.example.tracktrace.realtime;

import java.time.Instant;

public record UiEvent(
        String type,
        Object payload,
        Instant ts
) {}