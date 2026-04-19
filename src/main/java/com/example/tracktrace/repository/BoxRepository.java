package com.example.tracktrace.repository;

import com.example.tracktrace.entity.Box;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoxRepository extends JpaRepository<Box, Long> {
    boolean existsByBoxCode(String boxCode);

    List<Box> findByBoxCodeInAndTaskIdAndPalletIsNull(List<String> boxCodes, Long taskId);

    List<Box> findByTaskId(Long taskId);

    List<Box> findByPalletIdIn(List<Long> palletIds);
}