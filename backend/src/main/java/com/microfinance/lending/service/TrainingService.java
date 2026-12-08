package com.microfinance.lending.service;

import com.microfinance.lending.dto.TrainingAttendanceRequest;
import com.microfinance.lending.dto.TrainingAttendanceResponse;
import com.microfinance.lending.dto.TrainingProgramRequest;
import com.microfinance.lending.dto.TrainingProgramResponse;

import java.util.List;
import java.util.UUID;

public interface TrainingService {
    TrainingProgramResponse createProgram(TrainingProgramRequest request);
    List<TrainingProgramResponse> getAllPrograms();
    TrainingAttendanceResponse recordAttendance(TrainingAttendanceRequest request);
    List<TrainingAttendanceResponse> getOfficerAttendance(UUID officerId);
}
