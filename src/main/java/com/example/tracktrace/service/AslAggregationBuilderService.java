package com.example.tracktrace.service;

import com.example.tracktrace.entity.Box;
import com.example.tracktrace.entity.Pallet;
import com.example.tracktrace.entity.Task;
import com.example.tracktrace.entity.UnitAssignment;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.repository.BoxRepository;
import com.example.tracktrace.repository.PalletRepository;
import com.example.tracktrace.repository.TaskRepository;
import com.example.tracktrace.repository.UnitAssignmentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AslAggregationBuilderService {
    private final TaskRepository taskRepository;
    private final PalletRepository palletRepository;
    private final BoxRepository boxRepository;
    private final UnitAssignmentRepository unitRepository;
    private final ObjectMapper objectMapper;

    public String buildAggregationPayload(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));

        List<Pallet> pallets = palletRepository.findByTaskId(taskId);
        List<Box> allBoxes = boxRepository.findByTaskId(taskId);

        List<Long> boxIds = allBoxes.stream().map(Box::getId).toList();
        Map<Long, List<String>> unitsByBox;
        if (!boxIds.isEmpty()) {
            List<UnitAssignment> units = unitRepository.findByBoxIdIn(boxIds);
            unitsByBox = units.stream()
                    .collect(Collectors.groupingBy(
                            u -> u.getBox().getId(),
                            Collectors.mapping(UnitAssignment::getUnitCode, Collectors.toList())
                    ));
        } else {
            unitsByBox = new HashMap<>();
        }

        Map<Long, List<Box>> boxesByPallet = allBoxes.stream()
                .filter(b -> b.getPallet() != null)
                .collect(Collectors.groupingBy(b -> b.getPallet().getId()));

        List<Map<String, Object>> palletNodes = new ArrayList<>();
        for (Pallet p : pallets) {
            List<Box> palletBoxes = boxesByPallet.getOrDefault(p.getId(), List.of());
            List<Map<String, Object>> boxNodes = palletBoxes.stream().map(b -> Map.<String, Object>of(
                    "boxCode", b.getBoxCode(),
                    "gtin", b.getGtin(),
                    "unitCount", b.getUnitCount(),
                    "units", unitsByBox.getOrDefault(b.getId(), List.of())
            )).toList();

            palletNodes.add(Map.of(
                    "sscc", p.getSscc(),
                    "boxCount", p.getBoxCount(),
                    "boxes", boxNodes
            ));
        }

        List<Map<String, Object>> unpalletizedBoxes = allBoxes.stream()
                .filter(b -> b.getPallet() == null)
                .map(b -> Map.<String, Object>of(
                        "boxCode", b.getBoxCode(),
                        "gtin", b.getGtin(),
                        "unitCount", b.getUnitCount(),
                        "units", unitsByBox.getOrDefault(b.getId(), List.of())
                )).toList();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("taskId", task.getId());
        payload.put("taskCode", task.getTaskCode());
        payload.put("orderNumber", task.getProductionOrder().getOrderNumber());
        payload.put("productName", task.getProduct().getName());
        payload.put("gtin", task.getProduct().getGtin());
        payload.put("producedUnits", task.getProducedUnits());
        payload.put("producedBoxes", task.getProducedBoxes());
        payload.put("pallets", palletNodes);
        payload.put("unpalletizedBoxes", unpalletizedBoxes);

        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build ASL payload", e);
        }
    }
}