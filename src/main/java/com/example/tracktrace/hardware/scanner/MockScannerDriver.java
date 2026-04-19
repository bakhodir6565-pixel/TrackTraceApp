package com.example.tracktrace.hardware.scanner;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.ScannerDriver;
import org.springframework.stereotype.Component;

@Component
public class MockScannerDriver implements ScannerDriver {
    @Override
    public DriverType supportedDriver() {
        return DriverType.MOCK_SCANNER;
    }

    @Override
    public String read(HardwareDevice device) {
        return "MOCK_SCANNER_READ";
    }
}