package com.example.tracktrace.hardware.printer;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.DriverSettingsUtil;
import com.example.tracktrace.hardware.PrinterDriver;
import com.example.tracktrace.hardware.model.PrintCommand;
import com.example.tracktrace.hardware.model.PrintResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GenericHttpPrinterDriver implements PrinterDriver {
    private final RestTemplate restTemplate;
    private final DriverSettingsUtil settingsUtil;

    @Override
    public DriverType supportedDriver() {
        return DriverType.GENERIC_HTTP_PRINTER;
    }

    @Override
    public PrintResult print(HardwareDevice device, PrintCommand command) {
        var st = settingsUtil.settings(device);
        String path = settingsUtil.str(st, "printPath", "/print");
        String url = settingsUtil.joinUrl(device.getBaseUrl(), path);

        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        if (device.getToken() != null && !device.getToken().isBlank()) h.setBearerAuth(device.getToken());

        Map<String, Object> payload = Map.of(
                "labelType", command.labelType(),
                "sscc", command.sscc(),
                "gtin", command.gtin(),
                "boxCount", command.boxCount(),
                "text", command.freeText() == null ? "" : command.freeText(),
                "rawZpl", command.rawZpl() == null ? "" : command.rawZpl()
        );

        ResponseEntity<String> resp = restTemplate.exchange(
                url, HttpMethod.POST, new HttpEntity<>(payload, h), String.class
        );

        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Printer HTTP failed: " + resp.getStatusCode());
        }

        return new PrintResult(true, "Printed via HTTP", "HTTP-" + UUID.randomUUID());
    }
}