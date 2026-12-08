package com.microfinance.lending.dto;

import com.microfinance.lending.enums.TrainingStatus;
import java.time.LocalDate;
import java.util.UUID;

public class TrainingAttendanceResponse {
    private UUID attendanceId;
    private UUID programId;
    private UUID officerId;
    private TrainingStatus status;
    private LocalDate certificationDate;

    public UUID getAttendanceId() { return attendanceId; }
    public void setAttendanceId(UUID attendanceId) { this.attendanceId = attendanceId; }
    public UUID getProgramId() { return programId; }
    public void setProgramId(UUID programId) { this.programId = programId; }
    public UUID getOfficerId() { return officerId; }
    public void setOfficerId(UUID officerId) { this.officerId = officerId; }
    public TrainingStatus getStatus() { return status; }
    public void setStatus(TrainingStatus status) { this.status = status; }
    public LocalDate getCertificationDate() { return certificationDate; }
    public void setCertificationDate(LocalDate certificationDate) { this.certificationDate = certificationDate; }
}
