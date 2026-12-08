package com.microfinance.lending.dto;

import com.microfinance.lending.enums.GuaranteeStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public class GuaranteeRequest {
    @NotNull(message = "Guarantor ID is required")
    private UUID guarantorId;

    @NotNull(message = "Guaranteed borrower ID is required")
    private UUID guaranteedBorrowerId;

    @NotNull(message = "Guarantee date is required")
    private LocalDate guaranteeDate;

    @NotNull(message = "Guarantee status is required")
    private GuaranteeStatus status;

    private String consentMetadata;

    public UUID getGuarantorId() { return guarantorId; }
    public void setGuarantorId(UUID guarantorId) { this.guarantorId = guarantorId; }
    public UUID getGuaranteedBorrowerId() { return guaranteedBorrowerId; }
    public void setGuaranteedBorrowerId(UUID guaranteedBorrowerId) { this.guaranteedBorrowerId = guaranteedBorrowerId; }
    public LocalDate getGuaranteeDate() { return guaranteeDate; }
    public void setGuaranteeDate(LocalDate guaranteeDate) { this.guaranteeDate = guaranteeDate; }
    public GuaranteeStatus getStatus() { return status; }
    public void setStatus(GuaranteeStatus status) { this.status = status; }
    public String getConsentMetadata() { return consentMetadata; }
    public void setConsentMetadata(String consentMetadata) { this.consentMetadata = consentMetadata; }
}
