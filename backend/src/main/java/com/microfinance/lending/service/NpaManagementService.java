package com.microfinance.lending.service;

import com.microfinance.lending.dto.WriteOffSubmissionRequest;
import com.microfinance.lending.dto.WriteOffRecoveryRequest;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.LegalNotice;
import com.microfinance.lending.entity.WriteOffRequest;
import com.microfinance.lending.entity.WriteOffRecovery;
import com.microfinance.lending.enums.NpaClassification;
import java.util.List;
import java.util.UUID;

public interface NpaManagementService {
    
    void evaluateNpaClassification(UUID delinquencyId);
    
    LegalNotice generateLegalNotice(UUID loanId, String generatedByUsername);
    LegalNotice approveLegalNotice(UUID noticeId, String username);
    LegalNotice rejectLegalNotice(UUID noticeId, String username);
    List<LegalNotice> getAllLegalNotices();
    
    WriteOffRequest submitWriteOffRequest(WriteOffSubmissionRequest request, String username);
    
    WriteOffRequest approveWriteOff(UUID writeOffId, String username);
    
    WriteOffRequest rejectWriteOff(UUID writeOffId, String adminUsername);
    
    WriteOffRecovery recordWriteOffRecovery(WriteOffRecoveryRequest request, String username);

    Loan manualNpaClassify(UUID loanId, com.microfinance.lending.enums.NpaClassification classification, String adminUsername);
}
