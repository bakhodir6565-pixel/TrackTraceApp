package com.example.tracktrace.hardware;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;

public interface ScannerDriver {
    DriverType supportedDriver();
    String read(HardwareDevice device);
}