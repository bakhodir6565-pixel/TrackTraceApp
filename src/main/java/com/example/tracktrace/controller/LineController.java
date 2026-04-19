package com.example.tracktrace.controller;

import com.example.tracktrace.dto.*;
import com.example.tracktrace.realtime.UiEventPublisher;
import com.example.tracktrace.service.PalletService;
import com.example.tracktrace.service.ScanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/line")
@RequiredArgsConstructor
public class LineController {
    private final ScanService scanService;
    private final PalletService palletService;
    private final UiEventPublisher uiEventPublisher;

    @PostMapping("/scan-unit")
    public ScanActionResponse scanUnit(@Valid @RequestBody ScanUnitRequest req) {
        ScanActionResponse response = scanService.scanUnit(req);
        uiEventPublisher.scan(Map.of(
            "code", req.rawCode(),
            "status", response.status(),
            "reason", response.reason()
        ));
        return response;
    }

    @PostMapping("/remove-unit")
    public ScanActionResponse removeUnit(@Valid @RequestBody RemoveUnitRequest req) {
        return scanService.removeUnit(req);
    }

    @PostMapping("/close-box")
    public ScanActionResponse closeBox(@Valid @RequestBody CloseBoxRequest req) {
        return scanService.closeBox(req);
    }

    @PostMapping("/close-pallet")
    public PalletCloseResponse closePallet(@Valid @RequestBody ClosePalletRequest req) {
        return palletService.closePallet(req);
    }


}