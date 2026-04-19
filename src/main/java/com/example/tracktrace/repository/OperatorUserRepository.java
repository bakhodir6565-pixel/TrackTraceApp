package com.example.tracktrace.repository;

import com.example.tracktrace.entity.OperatorUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OperatorUserRepository extends JpaRepository<OperatorUser, Long> {
    List<OperatorUser> findAllByOrderByIdAsc();
}