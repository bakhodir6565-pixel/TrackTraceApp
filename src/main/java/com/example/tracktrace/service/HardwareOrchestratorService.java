package com.example.tracktrace.service;

import com.example.tracktrace.dto.PrintTestRequest;
import com.example.tracktrace.dto.PrintTestResponse;
import com.example.tracktrace.dto.TriggerCameraRequest;
import com.example.tracktrace.dto.TriggerCameraResponse;
import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.entity.StationHardwareBinding;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.hardware.CameraDriver;
import com.example.tracktrace.hardware.PrinterDriver;
import com.example.tracktrace.hardware.model.CameraCommand;
import com.example.tracktrace.hardware.model.CameraScanResult;
import com.example.tracktrace.hardware.model.PrintCommand;
import com.example.tracktrace.hardware.model.PrintResult;
import com.example.tracktrace.repository.StationHardwareBindingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class HardwareOrchestratorService {
    private final StationHardwareBindingRepository bindingRepository;
    private final List<CameraDriver> cameraDrivers;
    private final List<PrinterDriver> printerDrivers;
    private final AlertService alertService;

    public TriggerCameraResponse triggerPalletCamera(TriggerCameraRequest req) {
        StationHardwareBinding binding = bindingRepository.findByStationId(req.stationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No hardware binding for station"));

        HardwareDevice camera = binding.getCameraDevice();
        if (camera == null) throw new ApiException(HttpStatus.CONFLICT, "No camera bound to station");
        if (!camera.isActive()) throw new ApiException(HttpStatus.CONFLICT, "Camera is inactive");

        CameraDriver driver = findCameraDriver(camera.getDriverType());

        int expected = req.expectedBoxes();
        int retries = req.maxRetries() == null || req.maxRetries() < 1 ? 3 : req.maxRetries();
        int timeoutMs = req.timeoutMs() == null || req.timeoutMs() < 100 ? 2000 : req.timeoutMs();

        LinkedHashSet<String> all = new LinkedHashSet<>();
        int attempts = 0;
        String lastMsg = "No response";

        for (int i = 0; i < retries; i++) {
            attempts++;
            try {
                CameraScanResult r = driver.scan(camera, new CameraCommand(expected, timeoutMs, req.fallbackCodes()));
                lastMsg = r.message();
                if (r.codes() != null) all.addAll(r.codes());
            } catch (Exception ex) {
                lastMsg = ex.getMessage();
                alertService.warn("CAMERA_TRIGGER_FAILED", "Camera attempt " + attempts + " failed: " + ex.getMessage(), "CAMERA");
            }

            if (all.size() >= expected) break;
        }

        boolean complete = all.size() >= expected;
        if (!complete) {
            alertService.warn(
                    "CAMERA_INCOMPLETE_READ",
                    "Camera read incomplete. expected=" + expected + ", got=" + all.size(),
                    "CAMERA"
            );
        }

        return new TriggerCameraResponse(complete, attempts, new ArrayList<>(all), lastMsg);
    }

    public PrintResult printSsccLabel(Long stationId, String sscc, String gtin, int boxCount) {
        StationHardwareBinding binding = bindingRepository.findByStationId(stationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No hardware binding for station"));

        HardwareDevice printer = binding.getPrinterDevice();
        if (printer == null) throw new ApiException(HttpStatus.CONFLICT, "No printer bound to station");
        if (!printer.isActive()) throw new ApiException(HttpStatus.CONFLICT, "Printer is inactive");

        PrinterDriver driver = findPrinterDriver(printer.getDriverType());
        PrintResult result = driver.print(printer, new PrintCommand("SSCC", sscc, gtin, boxCount, null, null));
        if (!result.success()) throw new RuntimeException("Print failed: " + result.message());
        return result;
    }

    public PrintTestResponse testPrint(PrintTestRequest req) {
        StationHardwareBinding binding = bindingRepository.findByStationId(req.stationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No hardware binding for station"));

        HardwareDevice printer = binding.getPrinterDevice();
        if (printer == null) throw new ApiException(HttpStatus.CONFLICT, "No printer bound to station");
        if (!printer.isActive()) throw new ApiException(HttpStatus.CONFLICT, "Printer is inactive");

        PrinterDriver driver = findPrinterDriver(printer.getDriverType());
        PrintResult result = driver.print(printer, new PrintCommand("TEST", null, null, null, req.text(), null));
        return new PrintTestResponse(result.success(), result.message(), result.jobId());
    }

    private CameraDriver findCameraDriver(DriverType type) {
        return cameraDrivers.stream()
                .filter(d -> d.supportedDriver() == type)
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_IMPLEMENTED, "No camera driver for " + type));
    }

    private PrinterDriver findPrinterDriver(DriverType type) {
        return printerDrivers.stream()
                .filter(d -> d.supportedDriver() == type)
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_IMPLEMENTED, "No printer driver for " + type));
    }
}