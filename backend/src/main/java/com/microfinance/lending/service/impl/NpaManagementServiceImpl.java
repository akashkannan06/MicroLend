package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.WriteOffSubmissionRequest;
import com.microfinance.lending.dto.WriteOffRecoveryRequest;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ApprovalStatus;
import com.microfinance.lending.enums.LegalNoticeStatus;
import com.microfinance.lending.enums.NpaClassification;
import com.microfinance.lending.enums.WriteOffStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.DelinquencyRecordRepository;
import com.microfinance.lending.repository.LegalNoticeRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.repository.WriteOffRecoveryRepository;
import com.microfinance.lending.repository.WriteOffRequestRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.NpaManagementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class NpaManagementServiceImpl implements NpaManagementService {

    private final DelinquencyRecordRepository delinquencyRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final WriteOffRequestRepository writeOffRepository;
    private final LegalNoticeRepository legalNoticeRepository;
    private final WriteOffRecoveryRepository writeOffRecoveryRepository;
    private final AuditService auditService;

    public NpaManagementServiceImpl(DelinquencyRecordRepository delinquencyRepository,
                                    LoanRepository loanRepository,
                                    UserRepository userRepository,
                                    WriteOffRequestRepository writeOffRepository,
                                    LegalNoticeRepository legalNoticeRepository,
                                    WriteOffRecoveryRepository writeOffRecoveryRepository,
                                    AuditService auditService) {
        this.delinquencyRepository = delinquencyRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.writeOffRepository = writeOffRepository;
        this.legalNoticeRepository = legalNoticeRepository;
        this.writeOffRecoveryRepository = writeOffRecoveryRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public void evaluateNpaClassification(UUID delinquencyId) {
        DelinquencyRecord record = delinquencyRepository.findById(delinquencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Delinquency record not found"));

        int dpd = record.getDaysPastDue();
        NpaClassification oldClass = record.getNpaClassification();
        NpaClassification newClass;

        if (dpd < 90) {
            newClass = NpaClassification.STANDARD;
        } else if (dpd <= 365) {
            newClass = NpaClassification.SUB_STANDARD;
        } else if (dpd <= 1095) {
            newClass = NpaClassification.DOUBTFUL;
        } else {
            newClass = NpaClassification.LOSS;
        }

        if (oldClass != newClass) {
            record.setNpaClassification(newClass);
            delinquencyRepository.save(record);
            
            auditService.logAction(
                    "LOAN",
                    record.getLoan().getLoanId().toString(),
                    "NPA_CLASSIFICATION_CHANGE",
                    null,
                    "Classification changed from " + oldClass + " to " + newClass
            );
        }
    }

    @Override
    @Transactional
    public LegalNotice generateLegalNotice(UUID loanId, String generatedByUsername) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        DelinquencyRecord record = delinquencyRepository.findByLoan_LoanId(loanId)
                .orElseThrow(() -> new IllegalStateException("Delinquency record not found for loan"));

        if (record.getDaysPastDue() < 90) {
            throw new IllegalArgumentException("Legal notice can only be generated for DPD 90+");
        }

        User generatedBy = userRepository.findByUsername(generatedByUsername)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        LegalNotice notice = new LegalNotice();
        notice.setLoan(loan);
        notice.setGeneratedDate(LocalDate.now());
        notice.setStatus(LegalNoticeStatus.GENERATED);
        notice.setApprovalStatus(ApprovalStatus.REQUESTED);
        
        notice = legalNoticeRepository.save(notice);
        
        auditService.logAction("LOAN", generatedByUsername, "GENERATE_LEGAL_NOTICE", 
            loanId.toString(), "Legal notice generated for loan: " + loan.getLoanNumber());
        
        return notice;
    }

    @Override
    @Transactional
    public LegalNotice approveLegalNotice(UUID noticeId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        LegalNotice notice = legalNoticeRepository.findById(noticeId)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));

        if (notice.getApprovalStatus() != ApprovalStatus.REQUESTED) {
            throw new IllegalStateException("Notice is not in REQUESTED state");
        }

        notice.setApprovalStatus(ApprovalStatus.APPROVED);
        notice.setApprovedBy(user);
        notice.setApprovedAt(LocalDateTime.now());
        notice = legalNoticeRepository.save(notice);

        auditService.logAction("LOAN", notice.getLoan().getLoanId().toString(), "APPROVE_LEGAL_NOTICE", user.getId(), null, "Approved Legal Notice ID: " + noticeId);

        return notice;
    }

    @Override
    @Transactional
    public LegalNotice rejectLegalNotice(UUID noticeId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        LegalNotice notice = legalNoticeRepository.findById(noticeId)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));

        if (notice.getApprovalStatus() != ApprovalStatus.REQUESTED) {
            throw new IllegalStateException("Notice is not in REQUESTED state");
        }

        notice.setApprovalStatus(ApprovalStatus.REJECTED);
        notice.setApprovedBy(user);
        notice.setApprovedAt(LocalDateTime.now());
        notice = legalNoticeRepository.save(notice);

        auditService.logAction("LOAN", notice.getLoan().getLoanId().toString(), "REJECT_LEGAL_NOTICE", user.getId(), null, "Rejected Legal Notice ID: " + noticeId);

        return notice;
    }

    @Override
    public List<LegalNotice> getAllLegalNotices() {
        return legalNoticeRepository.findAll();
    }

    @Override
    @Transactional
    public WriteOffRequest submitWriteOffRequest(WriteOffSubmissionRequest request, String username) {
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
                
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        WriteOffRequest writeOff = new WriteOffRequest();
        writeOff.setLoan(loan);
        writeOff.setRequestedBy(user);
        writeOff.setReason(request.getReason());
        writeOff.setAmount(request.getAmount());
        
        writeOff = writeOffRepository.save(writeOff);
        
        auditService.logAction("LOAN", loan.getLoanId().toString(), "SUBMIT_WRITE_OFF", user.getId(), null, "Write off requested for amount: " + request.getAmount());
        
        return writeOff;
    }

    @Override
    @Transactional
    public WriteOffRequest approveWriteOff(UUID writeOffId, String username) {
        WriteOffRequest request = writeOffRepository.findById(writeOffId)
                .orElseThrow(() -> new ResourceNotFoundException("Write off request not found"));
                
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getStatus() != WriteOffStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be approved");
        }

        request.setStatus(WriteOffStatus.APPROVED);
        request.setApprovedBy(user);
        request.setApprovedAt(LocalDateTime.now());
        
        request = writeOffRepository.save(request);
        
        // Mark loan as written off
        Loan loan = request.getLoan();
        loan.setLoanStatus(com.microfinance.lending.enums.LoanStatus.WRITTEN_OFF);
        loanRepository.save(loan);
        
        auditService.logAction("LOAN", loan.getLoanId().toString(), "APPROVE_WRITE_OFF", user.getId(), null, "Approved write off ID: " + writeOffId);
        
        return request;
    }

    @Override
    @Transactional
    public WriteOffRequest rejectWriteOff(UUID writeOffId, String username) {
        WriteOffRequest request = writeOffRepository.findById(writeOffId)
                .orElseThrow(() -> new ResourceNotFoundException("Write off request not found"));
                
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getStatus() != WriteOffStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be rejected");
        }

        request.setStatus(WriteOffStatus.REJECTED);
        request.setApprovedBy(user);
        request.setApprovedAt(LocalDateTime.now());
        
        request = writeOffRepository.save(request);
        
        auditService.logAction("LOAN", request.getLoan().getLoanId().toString(), "REJECT_WRITE_OFF", user.getId(), null, "Rejected write off ID: " + writeOffId);
        
        return request;
    }

    @Override
    @Transactional
    public WriteOffRecovery recordWriteOffRecovery(WriteOffRecoveryRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != com.microfinance.lending.enums.LoanStatus.WRITTEN_OFF) {
            throw new IllegalStateException("Can only record recovery for written-off loans.");
        }

        WriteOffRecovery recovery = new WriteOffRecovery();
        recovery.setLoan(loan);
        recovery.setRecoveryAmount(request.getRecoveryAmount());
        recovery.setRecoveryDate(request.getRecoveryDate());
        recovery.setPaymentMode(request.getPaymentMode());
        recovery.setReferenceNumber(request.getReferenceNumber());
        recovery.setRecordedBy(user);

        recovery = writeOffRecoveryRepository.save(recovery);

        auditService.logAction("LOAN", loan.getLoanId().toString(), "RECORD_WRITE_OFF_RECOVERY", user.getId(), null, "Recorded recovery amount: " + request.getRecoveryAmount());

        return recovery;
    }

    @Override
    @Transactional
    public Loan manualNpaClassify(UUID loanId, NpaClassification classification, String adminUsername) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));
        
        DelinquencyRecord record = delinquencyRepository.findByLoan_LoanId(loanId)
                .orElseThrow(() -> new IllegalStateException("Delinquency record not found"));

        record.setNpaClassification(classification);
        delinquencyRepository.save(record);
        
        auditService.logAction("ADMIN", adminUsername, "MANUAL_NPA_CLASSIFICATION", loan.getLoanId().toString(), 
            "Manually updated NPA classification to: " + classification.name());
            
        return loan;
    }
}
