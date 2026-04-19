package com.example.tracktrace.controller;

import com.example.tracktrace.dto.*;
import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.entity.StationHardwareBinding;
import com.example.tracktrace.enums.DeviceType;
import com.example.tracktrace.service.HardwareDeviceService;
import com.example.tracktrace.service.HardwareOrchestratorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hardware")
@RequiredArgsConstructor
public class HardwareController {
    private final HardwareDeviceService hardwareDeviceService;
    private final HardwareOrchestratorService orchestratorService;

    @PostMapping("/devices")
    public HardwareDevice createDevice(@Valid @RequestBody CreateHardwareDeviceRequest req) {
        return hardwareDeviceService.create(req);
    }

    @PutMapping("/devices/{id}")
    public HardwareDevice updateDevice(@PathVariable Long id, @Valid @RequestBody UpdateHardwareDeviceRequest req) {
        return hardwareDeviceService.update(id, req);
    }

    @GetMapping("/devices")
    public List<HardwareDevice> listDevices(
            @RequestParam(required = false) DeviceType deviceType,
            @RequestParam(required = false) Boolean active
    ) {
        return hardwareDeviceService.list(deviceType, active);
    }

    @PostMapping("/station-bindings")
    public StationHardwareBinding upsertBinding(@Valid @RequestBody CreateStationHardwareBindingRequest req) {
        return hardwareDeviceService.upsertBinding(req);
    }

    @GetMapping("/station-bindings/{stationId}")
    public StationHardwareBinding getBinding(@PathVariable Long stationId) {
        return hardwareDeviceService.getBindingByStation(stationId);
    }

    @PostMapping("/pallet-camera/trigger-read")
    public TriggerCameraResponse triggerPalletCamera(@Valid @RequestBody TriggerCameraRequest req) {
        return orchestratorService.triggerPalletCamera(req);
    }

    @PostMapping("/printers/test-print")
    public PrintTestResponse testPrint(@Valid @RequestBody PrintTestRequest req) {
        return orchestratorService.testPrint(req);
    }
}