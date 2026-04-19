package com.example.tracktrace.repository;

import com.example.tracktrace.entity.Pallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PalletRepository extends JpaRepository<Pallet, Long> {
    List<Pallet> findByTaskId(Long taskId);
}