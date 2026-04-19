package com.example.tracktrace.hardware;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.model.CameraCommand;
import com.example.tracktrace.hardware.model.CameraScanResult;

public interface CameraDriver {
    DriverType supportedDriver();
    CameraScanResult scan(HardwareDevice device, CameraCommand command);
}