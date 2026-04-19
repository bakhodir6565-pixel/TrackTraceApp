package com.example.tracktrace.repository;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DeviceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HardwareDeviceRepository extends JpaRepository<HardwareDevice, Long> {
    List<HardwareDevice> findByDeviceType(DeviceType deviceType);
    List<HardwareDevice> findByDeviceTypeAndActive(DeviceType deviceType, boolean active);
}