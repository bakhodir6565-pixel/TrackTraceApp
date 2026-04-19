package com.example.tracktrace.repository;

import com.example.tracktrace.entity.UnitAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UnitAssignmentRepository extends JpaRepository<UnitAssignment, Long> {
    Optional<UnitAssignment> findByUnitCode(String unitCode);

    Optional<UnitAssignment> findByUnitCodeAndTaskIdAndOperatorIdAndStationIdAndBoxIsNull(
            String unitCode, Long taskId, Long operatorId, Long stationId
    );

    List<UnitAssignment> findByOpenBoxIdAndBoxIsNull(Long openBoxId);

    List<UnitAssignment> findByBoxIdIn(List<Long> boxIds);
}