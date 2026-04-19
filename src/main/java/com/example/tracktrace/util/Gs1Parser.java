package com.example.tracktrace.util;

import com.example.tracktrace.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class Gs1Parser {

    public Gs1ParsedCode parse01And21(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Empty code");
        }

        String raw = rawCode.trim();
        // Expected pattern: 01 + 14-digit GTIN + 21 + serial
        if (!raw.startsWith("01") || raw.length() < 19) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid GS1 code format");
        }

        String gtin = raw.substring(2, 16);
        String ai21 = raw.substring(16, 18);
        if (!"21".equals(ai21)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid GS1 code format: AI(21) not found");
        }

        String serial = raw.substring(18);
        if (serial.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Serial is empty");
        }

        return new Gs1ParsedCode(raw, gtin, serial);
    }
}