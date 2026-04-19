package com.example.tracktrace.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class SsccGenerator {

    @Value("${app.sscc.company-prefix:0000000}")
    private String companyPrefix;

    private final AtomicLong sequence = new AtomicLong(1);

    public synchronized String nextSscc() {
        String prefix = companyPrefix;
        if (prefix == null || prefix.isBlank()) prefix = "0000000";

        // SSCC base length without check digit = 17
        // extension digit (1) + company prefix + serial reference
        String extensionDigit = "0";
        int serialLength = 17 - extensionDigit.length() - prefix.length();
        if (serialLength <= 0) {
            throw new IllegalStateException("Invalid company prefix length for SSCC");
        }

        String serialRef = String.format("%0" + serialLength + "d", sequence.getAndIncrement());
        String base17 = extensionDigit + prefix + serialRef;
        int check = mod10CheckDigit(base17);
        return base17 + check;
    }

    private int mod10CheckDigit(String digits) {
        int sum = 0;
        boolean multiplyBy3 = true;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            sum += d * (multiplyBy3 ? 3 : 1);
            multiplyBy3 = !multiplyBy3;
        }
        int mod = sum % 10;
        return (10 - mod) % 10;
    }
}