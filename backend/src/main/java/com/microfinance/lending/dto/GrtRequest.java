package com.microfinance.lending.dto;

import com.microfinance.lending.enums.GrtStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class GrtRequest {
    @NotNull(message = "GRT status is required")
    private GrtStatus status;

    private LocalDate grtDate;

    public GrtStatus getStatus() { return status; }
    public void setStatus(GrtStatus status) { this.status = status; }
    public LocalDate getGrtDate() { return grtDate; }
    public void setGrtDate(LocalDate grtDate) { this.grtDate = grtDate; }
}
