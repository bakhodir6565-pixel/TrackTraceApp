package com.example.tracktrace.hardware;

import com.example.tracktrace.entity.HardwareDevice;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DriverSettingsUtil {
    private final ObjectMapper objectMapper;

    public Map<String, Object> settings(HardwareDevice d) {
        if (d.getSettingsJson() == null || d.getSettingsJson().isBlank()) return Map.of();
        try {
            return objectMapper.readValue(d.getSettingsJson(), new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }

    public String str(Map<String, Object> map, String key, String def) {
        Object v = map.get(key);
        if (v == null) return def;
        String s = String.valueOf(v).trim();
        return s.isBlank() ? def : s;
    }

    public int intVal(Map<String, Object> map, String key, int def) {
        Object v = map.get(key);
        if (v == null) return def;
        try {
            return Integer.parseInt(String.valueOf(v));
        } catch (Exception e) {
            return def;
        }
    }

    public List<String> strList(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return List.of();

        if (v instanceof List<?> list) {
            return list.stream().map(String::valueOf).map(String::trim)
                    .filter(s -> !s.isBlank()).collect(Collectors.toList());
        }

        String s = String.valueOf(v).trim();
        if (s.isBlank()) return List.of();
        return Arrays.stream(s.split(",")).map(String::trim).filter(x -> !x.isBlank()).toList();
    }

    public String joinUrl(String baseUrl, String path) {
        if (baseUrl == null || baseUrl.isBlank()) return path;
        if (path == null || path.isBlank()) return baseUrl;
        boolean baseSlash = baseUrl.endsWith("/");
        boolean pathSlash = path.startsWith("/");
        if (baseSlash && pathSlash) return baseUrl + path.substring(1);
        if (!baseSlash && !pathSlash) return baseUrl + "/" + path;
        return baseUrl + path;
    }
}