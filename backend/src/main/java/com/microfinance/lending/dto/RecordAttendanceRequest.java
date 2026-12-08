package com.microfinance.lending.dto;

import com.microfinance.lending.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class RecordAttendanceRequest {
    @NotNull(message = "Borrower ID is required")
    private UUID borrowerId;

    @NotNull(message = "Attendance status is required")
    private AttendanceStatus status;

    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
}
