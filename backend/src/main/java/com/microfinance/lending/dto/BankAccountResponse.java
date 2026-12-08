package com.microfinance.lending.dto;

import com.microfinance.lending.enums.VerificationStatus;
import java.util.UUID;

public class BankAccountResponse {
    private UUID bankAccountId;
    private UUID borrowerId;
    private String accountNumber;
    private String ifscCode;
    private String bankName;
    private String accountHolderName;
    private VerificationStatus verificationStatus;
    private String pennyDropRef;

    public BankAccountResponse() {}

    public UUID getBankAccountId() { return bankAccountId; }
    public void setBankAccountId(UUID bankAccountId) { this.bankAccountId = bankAccountId; }
    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getPennyDropRef() { return pennyDropRef; }
    public void setPennyDropRef(String pennyDropRef) { this.pennyDropRef = pennyDropRef; }
}
