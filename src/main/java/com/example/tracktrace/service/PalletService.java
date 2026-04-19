package com.example.tracktrace.service;

import com.example.tracktrace.dto.ClosePalletRequest;
import com.example.tracktrace.dto.PalletCloseResponse;
import com.example.tracktrace.entity.Box;
import com.example.tracktrace.entity.Pallet;
import com.example.tracktrace.entity.Task;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.repository.BoxRepository;
import com.example.tracktrace.repository.PalletRepository;
import com.example.tracktrace.util.SsccGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PalletService {
    private final TaskService taskService;
    private final BoxRepository boxRepository;
    private final PalletRepository palletRepository;
    private final SsccGenerator ssccGenerator;
    private final HardwareOrchestratorService hardwareOrchestratorService;
    private final AlertService alertService;

    @Transactional
    public PalletCloseResponse closePallet(ClosePalletRequest req) {
        Task task = taskService.getActiveOrThrow();

        List<String> unique = req.boxCodes().stream().map(String::trim).distinct().toList();
        if (unique.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No box IDs provided");
        }

        List<Box> boxes = boxRepository.findByBoxCodeInAndTaskIdAndPalletIsNull(unique, task.getId());
        if (boxes.size() != unique.size()) {
            throw new ApiException(HttpStatus.CONFLICT, "Some box IDs are invalid/already palletized/not in task");
        }

        int m = task.getProduct().getBoxesPerPallet();
        if (!req.forceClose() && boxes.size() != m) {
            throw new ApiException(HttpStatus.CONFLICT, "Expected exactly M=" + m + " boxes");
        }
        if (req.forceClose() && boxes.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot force close empty pallet");
        }

        Pallet pallet = new Pallet();
        pallet.setTask(task);
        pallet.setSscc(ssccGenerator.nextSscc());
        pallet.setBoxCount(boxes.size());
        pallet.setClosedAt(OffsetDateTime.now());
        pallet = palletRepository.save(pallet);

        for (Box b : boxes) b.setPallet(pallet);
        boxRepository.saveAll(boxes);

        // Optional print if pallet station is provided and has printer bound
        if (req.palletStationId() != null) {
            try {
                hardwareOrchestratorService.printSsccLabel(
                        req.palletStationId(),
                        pallet.getSscc(),
                        task.getProduct().getGtin(),
                        boxes.size()
                );
            } catch (Exception ex) {
                alertService.error(
                        "PRINTER_SSCC_FAILED",
                        "Pallet created but SSCC print failed. palletId=" + pallet.getId() + ", error=" + ex.getMessage(),
                        "PRINTER"
                );
            }
        }

        return new PalletCloseResponse(pallet.getSscc(), boxes.size(), task.getId());
    }
}