package com.microfinance.lending.controller;

import com.microfinance.lending.dto.TrainingAttendanceRequest;
import com.microfinance.lending.dto.TrainingAttendanceResponse;
import com.microfinance.lending.dto.TrainingProgramRequest;
import com.microfinance.lending.dto.TrainingProgramResponse;
import com.microfinance.lending.service.TrainingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/training")
public class TrainingController {

    private final TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @PostMapping("/programs")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<TrainingProgramResponse> createProgram(@RequestBody TrainingProgramRequest request) {
        return ResponseEntity.ok(trainingService.createProgram(request));
    }

    @GetMapping("/programs")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<TrainingProgramResponse>> getAllPrograms() {
        return ResponseEntity.ok(trainingService.getAllPrograms());
    }

    @PostMapping("/attendance")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<TrainingAttendanceResponse> recordAttendance(@RequestBody TrainingAttendanceRequest request) {
        return ResponseEntity.ok(trainingService.recordAttendance(request));
    }

    @GetMapping("/attendance/{officerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<TrainingAttendanceResponse>> getOfficerAttendance(@PathVariable UUID officerId) {
        return ResponseEntity.ok(trainingService.getOfficerAttendance(officerId));
    }
}
