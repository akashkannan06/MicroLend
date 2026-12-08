package com.microfinance.lending.repository;

import com.microfinance.lending.entity.TrainingAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TrainingAttendanceRepository extends JpaRepository<TrainingAttendance, UUID> {
    Optional<TrainingAttendance> findByProgram_ProgramIdAndOfficer_Id(UUID programId, UUID officerId);
    List<TrainingAttendance> findByOfficer_Id(UUID officerId);
}
