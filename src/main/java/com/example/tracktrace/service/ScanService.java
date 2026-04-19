package com.example.tracktrace.service;

import com.example.tracktrace.dto.CloseBoxRequest;
import com.example.tracktrace.dto.RemoveUnitRequest;
import com.example.tracktrace.dto.ScanActionResponse;
import com.example.tracktrace.dto.ScanUnitRequest;
import com.example.tracktrace.entity.*;
import com.example.tracktrace.enums.*;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.repository.*;
import com.example.tracktrace.util.Gs1ParsedCode;
import com.example.tracktrace.util.Gs1Parser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScanService {
    private final TaskService taskService;
    private final TaskRepository taskRepository;
    private final OperatorUserRepository operatorRepository;
    private final StationRepository stationRepository;
    private final OpenBoxRepository openBoxRepository;
    private final UnitAssignmentRepository unitAssignmentRepository;
    private final BoxRepository boxRepository;
    private final Gs1Parser gs1Parser;
    private final AlertService alertService;
    private final AslOutboxService aslOutboxService;

    @Transactional
    public ScanActionResponse scanUnit(ScanUnitRequest req) {
        Task task;
        try {
            task = taskService.getActiveOrThrow();
        } catch (ApiException ex) {
            return bad(BadScanReason.NO_ACTIVE_TASK, ex.getMessage(), null, null, null);
        }

        OperatorUser operator = operatorRepository.findById(req.operatorId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Operator not found"));
        Station station = stationRepository.findById(req.stationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Station not found"));

        Gs1ParsedCode parsed;
        try {
            parsed = gs1Parser.parse01And21(req.rawCode());
        } catch (Exception ex) {
            return bad(BadScanReason.INVALID_CODE, "Invalid code format", null, null, task.getId());
        }

        if (!task.getProduct().getGtin().equals(parsed.gtin())) {
            return bad(BadScanReason.WRONG_GTIN, "GTIN does not match active task",
                    null, task.getProduct().getUnitsPerBox(), task.getId());
        }

        OpenBox openBox = getOrCreateOpenBox(task, operator, station);
        int required = task.getProduct().getUnitsPerBox();

        if (openBox.getGoodUnits() >= required) {
            return bad(BadScanReason.BOX_CAPACITY_REACHED, "Box is full. Scan box ID to close.",
                    openBox.getGoodUnits(), required, task.getId());
        }

        var existing = unitAssignmentRepository.findByUnitCode(parsed.raw());
        if (existing.isPresent()) {
            UnitAssignment old = existing.get();
            if (!old.getTask().getId().equals(task.getId())) {
                return bad(BadScanReason.ALREADY_IN_ANOTHER_TASK, "Unit already assigned in another task",
                        openBox.getGoodUnits(), required, task.getId());
            }
            if (old.getOperator().getId().equals(operator.getId())) {
                return bad(BadScanReason.DUPLICATE_SAME_OPERATOR, "Duplicate by same operator",
                        openBox.getGoodUnits(), required, task.getId());
            } else {
                return bad(BadScanReason.DUPLICATE_OTHER_OPERATOR, "Duplicate by another operator",
                        openBox.getGoodUnits(), required, task.getId());
            }
        }

        UnitAssignment a = new UnitAssignment();
        a.setUnitCode(parsed.raw());
        a.setGtin(parsed.gtin());
        a.setTask(task);
        a.setOperator(operator);
        a.setStation(station);
        a.setOpenBox(openBox);
        unitAssignmentRepository.save(a);

        openBox.setGoodUnits(openBox.getGoodUnits() + 1);
        openBoxRepository.save(openBox);

        return new ScanActionResponse(
                ScanStatus.GOOD, null, "GOOD",
                openBox.getGoodUnits(), required, task.getId()
        );
    }

    @Transactional
    public ScanActionResponse removeUnit(RemoveUnitRequest req) {
        Task task;
        try {
            task = taskService.getActiveOrThrow();
        } catch (ApiException ex) {
            return bad(BadScanReason.NO_ACTIVE_TASK, ex.getMessage(), null, null, null);
        }

        UnitAssignment assignment = unitAssignmentRepository
                .findByUnitCodeAndTaskIdAndOperatorIdAndStationIdAndBoxIsNull(
                        req.unitCode().trim(), task.getId(), req.operatorId(), req.stationId()
                )
                .orElse(null);

        if (assignment == null) {
            return bad(BadScanReason.NOT_FOUND, "Unit not found in current open box",
                    null, task.getProduct().getUnitsPerBox(), task.getId());
        }

        OpenBox openBox = assignment.getOpenBox();
        unitAssignmentRepository.delete(assignment);

        int newCount = Math.max(0, openBox.getGoodUnits() - 1);
        openBox.setGoodUnits(newCount);
        openBoxRepository.save(openBox);

        return new ScanActionResponse(
                ScanStatus.GOOD, null, "Removed",
                newCount, task.getProduct().getUnitsPerBox(), task.getId()
        );
    }

    @Transactional
    public ScanActionResponse closeBox(CloseBoxRequest req) {
        Task task;
        try {
            task = taskService.getActiveOrThrow();
        } catch (ApiException ex) {
            return bad(BadScanReason.NO_ACTIVE_TASK, ex.getMessage(), null, null, null);
        }

        OperatorUser operator = operatorRepository.findById(req.operatorId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Operator not found"));
        Station station = stationRepository.findById(req.stationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Station not found"));

        Gs1ParsedCode parsed;
        try {
            parsed = gs1Parser.parse01And21(req.rawBoxCode());
        } catch (Exception ex) {
            return bad(BadScanReason.INVALID_CODE, "Invalid box code format", null, null, task.getId());
        }

        if (!task.getProduct().getGtin().equals(parsed.gtin())) {
            return bad(BadScanReason.WRONG_GTIN, "Box GTIN does not match task GTIN",
                    null, task.getProduct().getUnitsPerBox(), task.getId());
        }

        if (boxRepository.existsByBoxCode(parsed.raw())) {
            return bad(BadScanReason.BOX_ALREADY_USED, "Box ID already used",
                    null, task.getProduct().getUnitsPerBox(), task.getId());
        }

        OpenBox openBox = openBoxRepository
                .findByTaskIdAndOperatorIdAndStationIdAndStatus(
                        task.getId(), operator.getId(), station.getId(), OpenBoxStatus.OPEN
                ).orElse(null);

        if (openBox == null) {
            return bad(BadScanReason.NO_OPEN_BOX, "No open box for this operator/station",
                    null, task.getProduct().getUnitsPerBox(), task.getId());
        }

        int goodUnits = openBox.getGoodUnits();
        int required = task.getProduct().getUnitsPerBox();

        if (!req.allowPartial() && goodUnits != required) {
            return bad(BadScanReason.INCOMPLETE_BOX, "Box needs exactly " + required + " GOOD units",
                    goodUnits, required, task.getId());
        }

        if (req.allowPartial() && goodUnits <= 0) {
            return bad(BadScanReason.EMPTY_BOX, "Cannot close empty box",
                    goodUnits, required, task.getId());
        }

        Box box = new Box();
        box.setBoxCode(parsed.raw());
        box.setGtin(parsed.gtin());
        box.setTask(task);
        box.setOperator(operator);
        box.setStation(station);
        box.setUnitCount(goodUnits);
        box.setClosedAt(OffsetDateTime.now());
        box = boxRepository.save(box);

        List<UnitAssignment> units = unitAssignmentRepository.findByOpenBoxIdAndBoxIsNull(openBox.getId());
        for (UnitAssignment unit : units) unit.setBox(box);
        unitAssignmentRepository.saveAll(units);

        openBox.setStatus(OpenBoxStatus.CLOSED);
        openBox.setClosedAt(OffsetDateTime.now());
        openBoxRepository.save(openBox);

        task.setProducedUnits(task.getProducedUnits() + goodUnits);
        task.setProducedBoxes(task.getProducedBoxes() + 1);
        autoCompleteTask(task);
        task = taskRepository.save(task);

        if (task.getStatus() == TaskStatus.COMPLETED) {
            aslOutboxService.enqueueAggregationForTask(task.getId());
        }

        return new ScanActionResponse(
                ScanStatus.GOOD, null, "Box closed",
                0, required, task.getId()
        );
    }

    private void autoCompleteTask(Task task) {
        boolean done = (task.getQuantityMode() == QuantityMode.UNIT && task.getProducedUnits() >= task.getPlannedQuantity())
                || (task.getQuantityMode() == QuantityMode.BOX && task.getProducedBoxes() >= task.getPlannedQuantity());

        if (done && task.getStatus() == TaskStatus.ACTIVE) {
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(OffsetDateTime.now());
        }
    }

    private OpenBox getOrCreateOpenBox(Task task, OperatorUser op, Station st) {
        return openBoxRepository.findByTaskIdAndOperatorIdAndStationIdAndStatus(
                task.getId(), op.getId(), st.getId(), OpenBoxStatus.OPEN
        ).orElseGet(() -> {
            OpenBox b = new OpenBox();
            b.setTask(task);
            b.setOperator(op);
            b.setStation(st);
            b.setStatus(OpenBoxStatus.OPEN);
            b.setGoodUnits(0);
            return openBoxRepository.save(b);
        });
    }

    private ScanActionResponse bad(BadScanReason reason, String message, Integer inBox, Integer required, Long taskId) {
        alertService.warn("BAD_SCAN_" + reason.name(), message, "SCAN");
        return new ScanActionResponse(ScanStatus.BAD, reason, message, inBox, required, taskId);
    }
}