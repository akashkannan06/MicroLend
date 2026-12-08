package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.DisbursementRequest;
import com.microfinance.lending.dto.DisbursementResponse;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.BatchStatus;
import com.microfinance.lending.enums.DisbursementMode;
import com.microfinance.lending.enums.DisbursementStatus;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.enums.VerificationStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.provider.PaymentGatewayProvider;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.DisbursementService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import com.microfinance.lending.event.DisbursementCompletedEvent;

@Service
public class DisbursementServiceImpl implements DisbursementService {

    private final DisbursementTransactionRepository disbursementTransactionRepository;
    private final DisbursementBatchRepository disbursementBatchRepository;
    private final LoanRepository loanRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final BankAccountRepository bankAccountRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PaymentGatewayProvider paymentGatewayProvider;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    public DisbursementServiceImpl(DisbursementTransactionRepository disbursementTransactionRepository,
                                   DisbursementBatchRepository disbursementBatchRepository,
                                   LoanRepository loanRepository,
                                   LoanApplicationRepository loanApplicationRepository,
                                   BankAccountRepository bankAccountRepository,
                                   UserRepository userRepository,
                                   BranchRepository branchRepository,
                                   PaymentGatewayProvider paymentGatewayProvider,
                                   AuditService auditService,
                                   ApplicationEventPublisher eventPublisher) {
        this.disbursementTransactionRepository = disbursementTransactionRepository;
        this.disbursementBatchRepository = disbursementBatchRepository;
        this.loanRepository = loanRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.paymentGatewayProvider = paymentGatewayProvider;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public DisbursementResponse initiateDisbursement(DisbursementRequest request) {
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.PENDING_DISBURSEMENT) {
            throw new IllegalStateException("Loan is not in PENDING_DISBURSEMENT state.");
        }

        // Prevent duplicate disbursements
        long activeCount = disbursementTransactionRepository.findByLoan_LoanId(loan.getLoanId()).stream()
                .filter(d -> d.getStatus() == DisbursementStatus.SUCCESS || d.getStatus() == DisbursementStatus.PROCESSING || d.getStatus() == DisbursementStatus.PENDING_APPROVAL)
                .count();
        if (activeCount > 0) {
            throw new IllegalStateException("An active or successful disbursement already exists for this loan.");
        }

        User initiator = userRepository.findById(request.getInitiatedBy())
                .orElseThrow(() -> new ResourceNotFoundException("Initiator not found"));

        DisbursementTransaction txn = new DisbursementTransaction();
        txn.setLoan(loan);
        txn.setAmount(request.getAmount());
        txn.setMode(request.getMode());
        txn.setInitiatedBy(initiator);

        if (request.getMode() == DisbursementMode.CASH) {
            txn.setStatus(DisbursementStatus.PENDING_APPROVAL);
            txn = disbursementTransactionRepository.save(txn);
            auditService.logAction("DisbursementTransaction", txn.getDisbursementId().toString(), "DISBURSEMENT_INITIATED", initiator.getId(), null, "Cash disbursement initiated");
            return mapToResponse(txn);
        }

        // Bank channels require bank account verification
        if (request.getBankAccountId() == null) {
            throw new IllegalArgumentException("Bank account is required for NEFT/RTGS/UPI disbursements.");
        }

        BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        if (bankAccount.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new IllegalStateException("Bank account is not verified. Penny drop verification is mandatory.");
        }

        txn.setStatus(DisbursementStatus.PROCESSING);
        
        // Call Gateway
        String gatewayRef = paymentGatewayProvider.initiateTransfer(bankAccount.getAccountNumber(), bankAccount.getIfscCode(), request.getAmount(), txn.getDisbursementId() != null ? txn.getDisbursementId().toString() : UUID.randomUUID().toString());
        txn.setReferenceNumber(gatewayRef);
        
        txn = disbursementTransactionRepository.save(txn);
        auditService.logAction("DisbursementTransaction", txn.getDisbursementId().toString(), "DISBURSEMENT_INITIATED", initiator.getId(), null, "Disbursement processing via " + request.getMode());
        
        return mapToResponse(txn);
    }

    @Override
    @Transactional
    public DisbursementResponse approveCashDisbursement(UUID disbursementId, UUID approvedBy) {
        DisbursementTransaction txn = disbursementTransactionRepository.findById(disbursementId)
                .orElseThrow(() -> new ResourceNotFoundException("Disbursement not found"));

        if (txn.getMode() != DisbursementMode.CASH || txn.getStatus() != DisbursementStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Invalid transaction state for cash approval.");
        }

        User approver = userRepository.findById(approvedBy)
                .orElseThrow(() -> new ResourceNotFoundException("Approver not found"));

        txn.setStatus(DisbursementStatus.SUCCESS);
        txn.setApprovedBy(approver);
        txn.setDisbursedAt(LocalDateTime.now());
        txn.setReferenceNumber("CASH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        // Activate loan
        Loan loan = txn.getLoan();
        loan.setLoanStatus(LoanStatus.ACTIVE);
        loanRepository.save(loan);
        
        LoanApplication application = loan.getApplication();
        if (application != null) {
            application.setStatus(com.microfinance.lending.enums.ApplicationStatus.DISBURSED);
            loanApplicationRepository.save(application);
        }

        txn = disbursementTransactionRepository.save(txn);
        auditService.logAction("DisbursementTransaction", txn.getDisbursementId().toString(), "DISBURSEMENT_APPROVED", approver.getId(), null, "Cash disbursement approved");
        eventPublisher.publishEvent(new DisbursementCompletedEvent(this, txn));

        return mapToResponse(txn);
    }

    @Override
    @Transactional
    public DisbursementResponse processMockGatewayCallback(UUID disbursementId, String status, String bankResponse) {
        DisbursementTransaction txn = disbursementTransactionRepository.findById(disbursementId)
                .orElseThrow(() -> new ResourceNotFoundException("Disbursement not found"));

        if (txn.getStatus() != DisbursementStatus.PROCESSING) {
            throw new IllegalStateException("Disbursement is not in PROCESSING state.");
        }

        txn.setBankResponse(bankResponse);

        if ("SUCCESS".equalsIgnoreCase(status)) {
            txn.setStatus(DisbursementStatus.SUCCESS);
            txn.setDisbursedAt(LocalDateTime.now());
            
            Loan loan = txn.getLoan();
            loan.setLoanStatus(LoanStatus.ACTIVE);
            loanRepository.save(loan);
            
            LoanApplication application = loan.getApplication();
            if (application != null) {
                application.setStatus(com.microfinance.lending.enums.ApplicationStatus.DISBURSED);
                loanApplicationRepository.save(application);
            }
            
            auditService.logAction("DisbursementTransaction", txn.getDisbursementId().toString(), "DISBURSEMENT_SUCCESS", null, "Disbursement succeeded");
            eventPublisher.publishEvent(new DisbursementCompletedEvent(this, txn));
        } else {
            txn.setStatus(DisbursementStatus.FAILED);
            auditService.logAction("DisbursementTransaction", txn.getDisbursementId().toString(), "DISBURSEMENT_FAILED", null, "Disbursement failed: " + bankResponse);
        }

        return mapToResponse(disbursementTransactionRepository.save(txn));
    }

    @Override
    @Transactional
    public DisbursementResponse reinitiateDisbursement(UUID failedDisbursementId, UUID initiatedBy) {
        DisbursementTransaction failedTxn = disbursementTransactionRepository.findById(failedDisbursementId)
                .orElseThrow(() -> new ResourceNotFoundException("Disbursement not found"));

        if (failedTxn.getStatus() != DisbursementStatus.FAILED) {
            throw new IllegalStateException("Only FAILED disbursements can be reinitiated.");
        }

        failedTxn.setStatus(DisbursementStatus.REVERSED);
        disbursementTransactionRepository.save(failedTxn);

        User initiator = userRepository.findById(initiatedBy)
                .orElseThrow(() -> new ResourceNotFoundException("Initiator not found"));

        DisbursementTransaction newTxn = new DisbursementTransaction();
        newTxn.setLoan(failedTxn.getLoan());
        newTxn.setAmount(failedTxn.getAmount());
        newTxn.setMode(failedTxn.getMode());
        newTxn.setInitiatedBy(initiator);
        newTxn.setStatus(DisbursementStatus.PROCESSING);
        
        // Re-call gateway
        String gatewayRef = paymentGatewayProvider.initiateTransfer("mock_account", "mock_ifsc", newTxn.getAmount(), UUID.randomUUID().toString());
        newTxn.setReferenceNumber(gatewayRef);
        
        newTxn = disbursementTransactionRepository.save(newTxn);
        auditService.logAction("DisbursementTransaction", newTxn.getDisbursementId().toString(), "DISBURSEMENT_REINITIATED", initiator.getId(), failedDisbursementId.toString(), "Disbursement reinitiated");

        return mapToResponse(newTxn);
    }

    @Override
    @Transactional
    public Resource generateBulkNeftBatch(UUID branchId, UUID generatedBy) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        User user = userRepository.findById(generatedBy)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<DisbursementTransaction> pendingTxns = disbursementTransactionRepository.findAll().stream()
                .filter(t -> t.getLoan().getBranch().getId().equals(branchId))
                .filter(t -> t.getStatus() == DisbursementStatus.PROCESSING)
                .filter(t -> t.getMode() == DisbursementMode.NEFT || t.getMode() == DisbursementMode.RTGS)
                .filter(t -> t.getBatch() == null)
                .collect(Collectors.toList());

        if (pendingTxns.isEmpty()) {
            throw new IllegalStateException("No pending NEFT/RTGS disbursements found for batch generation.");
        }

        DisbursementBatch batch = new DisbursementBatch();
        batch.setBranch(branch);
        batch.setGeneratedBy(user);
        batch.setGeneratedDate(LocalDate.now());
        batch.setStatus(BatchStatus.GENERATED);
        batch.setFileReference("BATCH-" + UUID.randomUUID().toString().substring(0, 8));
        
        batch = disbursementBatchRepository.save(batch);

        StringBuilder csvContent = new StringBuilder();
        csvContent.append("ReferenceNumber,Amount,LoanNumber\n");

        for (DisbursementTransaction txn : pendingTxns) {
            txn.setBatch(batch);
            disbursementTransactionRepository.save(txn);
            csvContent.append(txn.getReferenceNumber()).append(",")
                      .append(txn.getAmount()).append(",")
                      .append(txn.getLoan().getLoanNumber()).append("\n");
        }

        auditService.logAction("DisbursementBatch", batch.getBatchId().toString(), "BULK_BATCH_CREATED", user.getId(), null, "Bulk NEFT batch generated");

        return new ByteArrayResource(csvContent.toString().getBytes());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisbursementResponse> getPendingCashApprovals() {
        return disbursementTransactionRepository.findByModeAndStatus(DisbursementMode.CASH, DisbursementStatus.PENDING_APPROVAL)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private DisbursementResponse mapToResponse(DisbursementTransaction txn) {
        DisbursementResponse response = new DisbursementResponse();
        response.setDisbursementId(txn.getDisbursementId());
        response.setLoanId(txn.getLoan().getLoanId());
        response.setAmount(txn.getAmount());
        response.setMode(txn.getMode());
        response.setStatus(txn.getStatus());
        response.setReferenceNumber(txn.getReferenceNumber());
        response.setBankResponse(txn.getBankResponse());
        response.setInitiatedBy(txn.getInitiatedBy().getId());
        response.setApprovedBy(txn.getApprovedBy() != null ? txn.getApprovedBy().getId() : null);
        response.setBatchId(txn.getBatch() != null ? txn.getBatch().getBatchId() : null);
        response.setDisbursedAt(txn.getDisbursedAt());
        return response;
    }
}
