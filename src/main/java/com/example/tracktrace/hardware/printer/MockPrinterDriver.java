package com.example.tracktrace.hardware.printer;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.PrinterDriver;
import com.example.tracktrace.hardware.model.PrintCommand;
import com.example.tracktrace.hardware.model.PrintResult;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockPrinterDriver implements PrinterDriver {
    @Override
    public DriverType supportedDriver() {
        return DriverType.MOCK_PRINTER;
    }

    @Override
    public PrintResult print(HardwareDevice device, PrintCommand command) {
        return new PrintResult(true, "MOCK printed", "MOCK-" + UUID.randomUUID());
    }
}