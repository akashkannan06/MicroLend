package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.TrainingAttendanceRequest;
import com.microfinance.lending.dto.TrainingAttendanceResponse;
import com.microfinance.lending.dto.TrainingProgramRequest;
import com.microfinance.lending.dto.TrainingProgramResponse;
import com.microfinance.lending.entity.TrainingAttendance;
import com.microfinance.lending.entity.TrainingProgram;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.repository.TrainingAttendanceRepository;
import com.microfinance.lending.repository.TrainingProgramRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.TrainingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TrainingServiceImpl implements TrainingService {

    private final TrainingProgramRepository programRepository;
    private final TrainingAttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public TrainingServiceImpl(TrainingProgramRepository programRepository,
                               TrainingAttendanceRepository attendanceRepository,
                               UserRepository userRepository,
                               AuditService auditService) {
        this.programRepository = programRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public TrainingProgramResponse createProgram(TrainingProgramRequest request) {
        TrainingProgram program = new TrainingProgram();
        program.setTitle(request.getTitle());
        program.setDescription(request.getDescription());
        program.setStartDate(request.getStartDate());
        program.setEndDate(request.getEndDate());
        program.setRequiredRole(request.getRequiredRole());
        
        program = programRepository.save(program);
        
        auditService.logAction("TrainingProgram", program.getProgramId().toString(), "TRAINING_CREATED", null, program.getTitle());
        
        return mapToProgramResponse(program);
    }

    @Override
    public List<TrainingProgramResponse> getAllPrograms() {
        return programRepository.findAll().stream()
                .map(this::mapToProgramResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TrainingAttendanceResponse recordAttendance(TrainingAttendanceRequest request) {
        TrainingProgram program = programRepository.findById(request.getProgramId())
                .orElseThrow(() -> new RuntimeException("Training Program not found"));
        
        User officer = userRepository.findById(request.getOfficerId())
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        TrainingAttendance attendance = attendanceRepository
                .findByProgram_ProgramIdAndOfficer_Id(request.getProgramId(), request.getOfficerId())
                .orElse(new TrainingAttendance());
                
        attendance.setProgram(program);
        attendance.setOfficer(officer);
        attendance.setStatus(request.getStatus());
        attendance.setCertificationDate(request.getCertificationDate());
        
        attendance = attendanceRepository.save(attendance);
        
        auditService.logAction("TrainingAttendance", attendance.getAttendanceId().toString(), "ATTENDANCE_RECORDED", null, request.getStatus().name());
        
        return mapToAttendanceResponse(attendance);
    }

    @Override
    public List<TrainingAttendanceResponse> getOfficerAttendance(UUID officerId) {
        return attendanceRepository.findByOfficer_Id(officerId).stream()
                .map(this::mapToAttendanceResponse)
                .collect(Collectors.toList());
    }
    
    private TrainingProgramResponse mapToProgramResponse(TrainingProgram program) {
        TrainingProgramResponse response = new TrainingProgramResponse();
        response.setProgramId(program.getProgramId());
        response.setTitle(program.getTitle());
        response.setDescription(program.getDescription());
        response.setStartDate(program.getStartDate());
        response.setEndDate(program.getEndDate());
        response.setRequiredRole(program.getRequiredRole());
        return response;
    }
    
    private TrainingAttendanceResponse mapToAttendanceResponse(TrainingAttendance attendance) {
        TrainingAttendanceResponse response = new TrainingAttendanceResponse();
        response.setAttendanceId(attendance.getAttendanceId());
        response.setProgramId(attendance.getProgram().getProgramId());
        response.setOfficerId(attendance.getOfficer().getId());
        response.setStatus(attendance.getStatus());
        response.setCertificationDate(attendance.getCertificationDate());
        return response;
    }
}
