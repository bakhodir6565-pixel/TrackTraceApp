package com.example.tracktrace.service;

import com.example.tracktrace.dto.CreateHardwareDeviceRequest;
import com.example.tracktrace.dto.CreateStationHardwareBindingRequest;
import com.example.tracktrace.dto.UpdateHardwareDeviceRequest;
import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.entity.Station;
import com.example.tracktrace.entity.StationHardwareBinding;
import com.example.tracktrace.enums.DeviceType;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.repository.HardwareDeviceRepository;
import com.example.tracktrace.repository.StationHardwareBindingRepository;
import com.example.tracktrace.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HardwareDeviceService {
    private final HardwareDeviceRepository deviceRepository;
    private final StationHardwareBindingRepository bindingRepository;
    private final StationRepository stationRepository;

    @Transactional
    public HardwareDevice create(CreateHardwareDeviceRequest req) {
        HardwareDevice d = new HardwareDevice();
        map(d, req.name(), req.deviceType(), req.driverType(), req.baseUrl(), req.host(), req.port(),
                req.username(), req.password(), req.token(), req.settingsJson(), req.active());
        return deviceRepository.save(d);
    }

    @Transactional
    public HardwareDevice update(Long id, UpdateHardwareDeviceRequest req) {
        HardwareDevice d = deviceRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Device not found"));
        map(d, req.name(), req.deviceType(), req.driverType(), req.baseUrl(), req.host(), req.port(),
                req.username(), req.password(), req.token(), req.settingsJson(), req.active());
        return deviceRepository.save(d);
    }

    public List<HardwareDevice> list(DeviceType type, Boolean active) {
        if (type == null) return deviceRepository.findAll();
        if (active == null) return deviceRepository.findByDeviceType(type);
        return deviceRepository.findByDeviceTypeAndActive(type, active);
    }

    @Transactional
    public StationHardwareBinding upsertBinding(CreateStationHardwareBindingRequest req) {
        Station station = stationRepository.findById(req.stationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Station not found"));

        HardwareDevice scanner = loadByType(req.scannerDeviceId(), DeviceType.SCANNER);
        HardwareDevice camera = loadByType(req.cameraDeviceId(), DeviceType.CAMERA);
        HardwareDevice printer = loadByType(req.printerDeviceId(), DeviceType.PRINTER);

        StationHardwareBinding b = bindingRepository.findByStationId(station.getId()).orElseGet(StationHardwareBinding::new);
        b.setStation(station);
        b.setScannerDevice(scanner);
        b.setCameraDevice(camera);
        b.setPrinterDevice(printer);

        return bindingRepository.save(b);
    }

    public StationHardwareBinding getBindingByStation(Long stationId) {
        return bindingRepository.findByStationId(stationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No binding for station"));
    }

    private HardwareDevice loadByType(Long id, DeviceType type) {
        if (id == null) return null;
        HardwareDevice d = deviceRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Device not found: " + id));
        if (d.getDeviceType() != type) {
            throw new ApiException(HttpStatus.CONFLICT, "Device " + id + " is not " + type);
        }
        return d;
    }

    private void map(HardwareDevice d,
                     String name,
                     DeviceType deviceType,
                     com.example.tracktrace.enums.DriverType driverType,
                     String baseUrl,
                     String host,
                     Integer port,
                     String username,
                     String password,
                     String token,
                     String settingsJson,
                     boolean active) {
        d.setName(name);
        d.setDeviceType(deviceType);
        d.setDriverType(driverType);
        d.setBaseUrl(baseUrl);
        d.setHost(host);
        d.setPort(port);
        d.setUsername(username);
        d.setPassword(password);
        d.setToken(token);
        d.setSettingsJson(settingsJson);
        d.setActive(active);
    }
}