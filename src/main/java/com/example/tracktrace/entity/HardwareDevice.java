package com.example.tracktrace.entity;

import com.example.tracktrace.enums.DeviceType;
import com.example.tracktrace.enums.DriverType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hardware_devices", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
@Getter @Setter @NoArgsConstructor
public class HardwareDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceType deviceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DriverType driverType;

    private String baseUrl;
    private String host;
    private Integer port;

    private String username;
    private String password;
    private String token;

    @Lob
    private String settingsJson;

    @Column(nullable = false)
    private boolean active = true;
}