package com.example.tracktrace.hardware.camera;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.CameraDriver;
import com.example.tracktrace.hardware.CameraResponseParser;
import com.example.tracktrace.hardware.DriverSettingsUtil;
import com.example.tracktrace.hardware.model.CameraCommand;
import com.example.tracktrace.hardware.model.CameraScanResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class GenericHttpCameraDriver implements CameraDriver {
    private final RestTemplate restTemplate;
    private final DriverSettingsUtil settingsUtil;

    @Override
    public DriverType supportedDriver() {
        return DriverType.GENERIC_HTTP_CAMERA;
    }

    @Override
    public CameraScanResult scan(HardwareDevice device, CameraCommand command) {
        Map<String, Object> st = settingsUtil.settings(device);
        String path = settingsUtil.str(st, "triggerPath", "/trigger-read");
        String url = settingsUtil.joinUrl(device.getBaseUrl(), path);

        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        if (device.getToken() != null && !device.getToken().isBlank()) {
            h.setBearerAuth(device.getToken());
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("trigger", true);
        payload.put("expectedCount", command.expectedCount());
        payload.put("timeoutMs", command.timeoutMs());

        ResponseEntity<Object> resp = restTemplate.exchange(
                url, HttpMethod.POST, new HttpEntity<>(payload, h), Object.class
        );

        List<String> codes = CameraResponseParser.extractCodes(resp.getBody());
        return new CameraScanResult(true, codes, String.valueOf(resp.getBody()), "HTTP camera read");
    }
}