package com.example.tracktrace.controller;

import com.example.tracktrace.dto.OperatorOptionDto;
import com.example.tracktrace.dto.StationOptionDto;
import com.example.tracktrace.repository.OperatorUserRepository;
import com.example.tracktrace.repository.StationRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/master")
public class MasterLookupController {

    private final OperatorUserRepository operatorUserRepository;
    private final StationRepository stationRepository;

    public MasterLookupController(OperatorUserRepository operatorUserRepository,
                                  StationRepository stationRepository) {
        this.operatorUserRepository = operatorUserRepository;
        this.stationRepository = stationRepository;
    }

    @GetMapping("/operators")
    public List<OperatorOptionDto> listOperators() {
        return operatorUserRepository.findAllByOrderByIdAsc().stream()
                .map(op -> new OperatorOptionDto(op.getId(), op.getUsername(), op.getFullName()))
                .toList();
    }

    @GetMapping("/stations")
    public List<StationOptionDto> listStations() {
        return stationRepository.findAllByOrderByIdAsc().stream()
                .map(s -> new StationOptionDto(s.getId(), s.getName(), String.valueOf(s.getType())))
                .toList();
    }
}