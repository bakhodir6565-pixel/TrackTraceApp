package com.example.tracktrace.hardware;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.model.PrintCommand;
import com.example.tracktrace.hardware.model.PrintResult;

public interface PrinterDriver {
    DriverType supportedDriver();
    PrintResult print(HardwareDevice device, PrintCommand command);
}