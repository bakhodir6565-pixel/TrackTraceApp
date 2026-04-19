package com.example.tracktrace.repository;

import com.example.tracktrace.entity.StationHardwareBinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StationHardwareBindingRepository extends JpaRepository<StationHardwareBinding, Long> {
    Optional<StationHardwareBinding> findByStationId(Long stationId);
}