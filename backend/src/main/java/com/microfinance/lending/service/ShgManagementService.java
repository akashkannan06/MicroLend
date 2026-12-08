package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ShgGrade;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ShgManagementService {
    JlgGroup linkBankAccount(UUID groupId, String bankAccountNumber, String ifscCode);
    
    ShgSavings recordSavings(ShgSavingsRequest request, String username);
    List<ShgSavingsPassbookResponse> getPassbook(UUID borrowerId);
    
    BigDecimal calculateCorpus(UUID groupId);
    
    ShgInternalLoan issueInternalLoan(ShgInternalLoanRequest request);
    ShgInternalLoan recordInternalLoanRepayment(UUID internalLoanId, BigDecimal amount);
    
    ShgMeeting recordMeeting(ShgMeetingRequest request);
    
    ShgGrade gradeShg(UUID groupId);
    
    ShgProfitDistribution distributeProfit(UUID groupId, int year);
    
    ShgCapacityBuilding recordCapacityBuilding(ShgCapacityBuildingRequest request);
}
