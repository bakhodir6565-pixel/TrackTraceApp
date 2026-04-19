package com.example.tracktrace.service;

import com.example.tracktrace.dto.StartSessionRequest;
import com.example.tracktrace.entity.OperatorSession;
import com.example.tracktrace.entity.OperatorUser;
import com.example.tracktrace.entity.Station;
import com.example.tracktrace.enums.SessionStatus;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.repository.OperatorSessionRepository;
import com.example.tracktrace.repository.OperatorUserRepository;
import com.example.tracktrace.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class OperatorSessionService {
    private final OperatorSessionRepository sessionRepository;
    private final OperatorUserRepository operatorRepository;
    private final StationRepository stationRepository;

    @Transactional
    public OperatorSession start(StartSessionRequest req) {
        OperatorUser operator = operatorRepository.findById(req.operatorId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Operator not found"));
        Station station = stationRepository.findById(req.stationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Station not found"));

        sessionRepository.findByStationIdAndStatus(station.getId(), SessionStatus.ACTIVE).ifPresent(s -> {
            throw new ApiException(HttpStatus.CONFLICT, "Station already has active operator");
        });

        sessionRepository.findByOperatorIdAndStatus(operator.getId(), SessionStatus.ACTIVE).ifPresent(old -> {
            old.setStatus(SessionStatus.PAUSED);
            old.setPausedAt(OffsetDateTime.now());
            sessionRepository.save(old);
        });

        OperatorSession s = new OperatorSession();
        s.setOperator(operator);
        s.setStation(station);
        s.setStatus(SessionStatus.ACTIVE);
        return sessionRepository.save(s);
    }

    @Transactional
    public OperatorSession pause(Long id) {
        OperatorSession s = get(id);
        if (s.getStatus() != SessionStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Session is not ACTIVE");
        }
        s.setStatus(SessionStatus.PAUSED);
        s.setPausedAt(OffsetDateTime.now());
        return sessionRepository.save(s);
    }

    @Transactional
    public OperatorSession resume(Long id) {
        OperatorSession s = get(id);
        if (s.getStatus() != SessionStatus.PAUSED) {
            throw new ApiException(HttpStatus.CONFLICT, "Session is not PAUSED");
        }
        sessionRepository.findByStationIdAndStatus(s.getStation().getId(), SessionStatus.ACTIVE).ifPresent(active -> {
            if (!active.getId().equals(id)) {
                throw new ApiException(HttpStatus.CONFLICT, "Station already occupied by active session");
            }
        });
        s.setStatus(SessionStatus.ACTIVE);
        s.setResumedAt(OffsetDateTime.now());
        return sessionRepository.save(s);
    }

    @Transactional
    public OperatorSession close(Long id) {
        OperatorSession s = get(id);
        s.setStatus(SessionStatus.CLOSED);
        s.setEndedAt(OffsetDateTime.now());
        return sessionRepository.save(s);
    }

    public OperatorSession get(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Session not found"));
    }
}