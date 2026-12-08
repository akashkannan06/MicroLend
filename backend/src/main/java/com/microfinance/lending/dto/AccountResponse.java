package com.microfinance.lending.dto;

import com.microfinance.lending.enums.AccountType;
import lombok.Data;
import java.util.UUID;

public class AccountResponse {
    private UUID accountId;
    private String accountCode;
    private String accountName;
    private AccountType accountType;

    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }
    public String getAccountCode() { return accountCode; }
    public void setAccountCode(String accountCode) { this.accountCode = accountCode; }
    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }
    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }
}
