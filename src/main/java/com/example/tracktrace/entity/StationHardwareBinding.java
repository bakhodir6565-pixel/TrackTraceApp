package com.example.tracktrace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "station_hardware_bindings",
        uniqueConstraints = @UniqueConstraint(columnNames = "station_id"))
@Getter @Setter @NoArgsConstructor
public class StationHardwareBinding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "station_id")
    private Station station;

    @ManyToOne
    @JoinColumn(name = "scanner_device_id")
    private HardwareDevice scannerDevice;

    @ManyToOne
    @JoinColumn(name = "camera_device_id")
    private HardwareDevice cameraDevice;

    @ManyToOne
    @JoinColumn(name = "printer_device_id")
    private HardwareDevice printerDevice;
}