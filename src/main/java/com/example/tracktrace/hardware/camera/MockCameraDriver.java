package com.example.tracktrace.hardware.camera;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.CameraDriver;
import com.example.tracktrace.hardware.DriverSettingsUtil;
import com.example.tracktrace.hardware.model.CameraCommand;
import com.example.tracktrace.hardware.model.CameraScanResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MockCameraDriver implements CameraDriver {
    private final DriverSettingsUtil settingsUtil;

    @Override
    public DriverType supportedDriver() {
        return DriverType.MOCK_CAMERA;
    }

    @Override
    public CameraScanResult scan(HardwareDevice device, CameraCommand command) {
        if (command.fallbackCodes() != null && !command.fallbackCodes().isEmpty()) {
            return new CameraScanResult(true, command.fallbackCodes(), "fallback", "MOCK fallback");
        }

        var st = settingsUtil.settings(device);
        List<String> codes = new ArrayList<>(settingsUtil.strList(st, "mockCodes"));
        return new CameraScanResult(true, codes, "mock", "MOCK camera read");
    }
}