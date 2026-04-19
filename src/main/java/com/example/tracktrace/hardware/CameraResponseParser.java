package com.example.tracktrace.hardware;

import java.util.*;

public final class CameraResponseParser {
    private CameraResponseParser() {}

    public static List<String> extractCodes(Object body) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        walk(body, out);
        return new ArrayList<>(out);
    }

    @SuppressWarnings("unchecked")
    private static void walk(Object node, Set<String> out) {
        if (node == null) return;

        if (node instanceof String s) {
            addIfCode(s, out);
            return;
        }

        if (node instanceof Map<?, ?> map) {
            Object code = map.get("code");
            if (code instanceof String s) addIfCode(s, out);

            Object codes = map.get("codes");
            if (codes != null) walk(codes, out);

            for (Object v : map.values()) walk(v, out);
            return;
        }

        if (node instanceof Iterable<?> it) {
            for (Object v : it) walk(v, out);
        }
    }

    private static void addIfCode(String raw, Set<String> out) {
        String s = raw == null ? "" : raw.trim();
        if (s.startsWith("01") && s.length() >= 20) {
            out.add(s);
        }
    }
}