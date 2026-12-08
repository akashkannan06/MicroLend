package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ClaimStatus;
import com.microfinance.lending.enums.PolicyStatus;
import com.microfinance.lending.enums.SettlementStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.InsuranceService;
import com.microfinance.lending.service.LoanService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InsuranceServiceImpl implements InsuranceService {

    private final NomineeRepository nomineeRepository;
    private final LoanInsurancePolicyRepository policyRepository;
    private final InsuranceClaimRepository claimRepository;
    private final InsuranceSettlementTransactionRepository settlementRepository;
    private final ShgGroupInsuranceRepository shgPolicyRepository;
    private final BorrowerRepository borrowerRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final JlgGroupRepository groupRepository;
    private final LoanService loanService;
    private final AuditService auditService;

    @Value("${app.insurance.gst-rate:18.00}")
    private BigDecimal gstRate;

    public InsuranceServiceImpl(NomineeRepository nomineeRepository,
                                LoanInsurancePolicyRepository policyRepository,
                                InsuranceClaimRepository claimRepository,
                                InsuranceSettlementTransactionRepository settlementRepository,
                                ShgGroupInsuranceRepository shgPolicyRepository,
                                BorrowerRepository borrowerRepository,
                                LoanRepository loanRepository,
                                UserRepository userRepository,
                                JlgGroupRepository groupRepository,
                                LoanService loanService,
                                AuditService auditService) {
        this.nomineeRepository = nomineeRepository;
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
        this.settlementRepository = settlementRepository;
        this.shgPolicyRepository = shgPolicyRepository;
        this.borrowerRepository = borrowerRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.loanService = loanService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public NomineeResponse registerNominee(UUID borrowerId, NomineeRequest request) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        Nominee nominee = new Nominee();
        nominee.setBorrower(borrower);
        nominee.setName(request.getName());
        nominee.setRelationship(request.getRelationship());
        nominee.setDateOfBirth(request.getDateOfBirth());
        nominee.setContactNumber(request.getContactNumber());

        nominee = nomineeRepository.save(nominee);
        
        auditService.logAction("NOMINEE", nominee.getNomineeId().toString(), "NOMINEE_REGISTERED", null, null, null);

        return mapToNomineeResponse(nominee);
    }

    @Override
    public List<NomineeResponse> getNominees(UUID borrowerId) {
        return nomineeRepository.findByBorrower_Id(borrowerId).stream()
                .map(this::mapToNomineeResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public LoanInsurancePolicy generatePolicyForLoan(Loan loan) {
        LoanProduct product = loan.getApplication().getProduct();
        BigDecimal premiumPct = product.getInsurancePremiumPct();
        if (premiumPct == null || premiumPct.compareTo(BigDecimal.ZERO) <= 0) {
            return null; // Not eligible for insurance
        }

        BigDecimal premium = loan.getPrincipalAmount().multiply(premiumPct).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal gst = premium.multiply(gstRate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        LoanInsurancePolicy policy = new LoanInsurancePolicy();
        policy.setLoan(loan);
        policy.setCertificateNumber("INS-" + loan.getLoanNumber());
        policy.setCoverageAmount(loan.getPrincipalAmount());
        policy.setPremiumAmount(premium);
        policy.setGstAmount(gst);
        policy.setStartDate(loan.getDisbursementDate());
        policy.setEndDate(loan.getMaturityDate());
        policy.setStatus(PolicyStatus.ACTIVE);

        policy = policyRepository.save(policy);
        
        auditService.logAction("INSURANCE_POLICY", policy.getPolicyId().toString(), "POLICY_CREATED", null, null, null);

        return policy;
    }

    @Override
    public InsurancePolicyResponse getPolicyByLoanId(UUID loanId) {
        LoanInsurancePolicy policy = policyRepository.findByLoan_LoanId(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found for loan"));
        return mapToPolicyResponse(policy);
    }

    @Override
    @Transactional
    public InsuranceClaimResponse initiateClaim(ClaimInitiationRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        InsuranceClaim claim = new InsuranceClaim();
        claim.setLoan(loan);
        claim.setBorrower(loan.getBorrower());
        claim.setDeathDate(request.getDeathDate());
        claim.setClaimAmount(request.getClaimAmount());
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setRecordedBy(user);

        // Simple JSON serialization for documents array
        String docsJson = "[" + request.getDocuments().stream()
                .map(d -> "\"" + d + "\"")
                .collect(Collectors.joining(",")) + "]";
        claim.setDocuments(docsJson);

        claim = claimRepository.save(claim);
        
        // Update Policy Status
        policyRepository.findByLoan_LoanId(loan.getLoanId()).ifPresent(policy -> {
            policy.setStatus(PolicyStatus.CLAIMED);
            policyRepository.save(policy);
        });

        auditService.logAction("INSURANCE_CLAIM", claim.getClaimId().toString(), "CLAIM_INITIATED", user.getId(), null, null);

        return mapToClaimResponse(claim);
    }

    @Override
    @Transactional
    public InsuranceClaimResponse updateClaimStatus(UUID claimId, ClaimStatusUpdateRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        InsuranceClaim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (claim.getStatus() == ClaimStatus.SETTLED || claim.getStatus() == ClaimStatus.REJECTED) {
            throw new IllegalStateException("Cannot update status of SETTLED or REJECTED claim");
        }
        
        if (request.getStatus() == ClaimStatus.SETTLED) {
             throw new IllegalArgumentException("Use settle endpoint to settle claims");
        }

        claim.setStatus(request.getStatus());
        if (request.getInsurerReference() != null) {
            claim.setInsurerReference(request.getInsurerReference());
        }

        claim = claimRepository.save(claim);
        auditService.logAction("INSURANCE_CLAIM", claim.getClaimId().toString(), "CLAIM_STATUS_UPDATED", user.getId(), null, "{\"newStatus\":\"" + request.getStatus() + "\"}");

        return mapToClaimResponse(claim);
    }

    @Override
    @Transactional
    public InsuranceClaimResponse settleClaim(UUID claimId, ClaimSettlementRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        InsuranceClaim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (claim.getStatus() == ClaimStatus.SETTLED || claim.getStatus() == ClaimStatus.REJECTED) {
            throw new IllegalStateException("Cannot settle a claim that is already settled or rejected");
        }

        claim.setStatus(ClaimStatus.SETTLED);
        claim.setSettlementAmount(request.getSettlementAmount());
        claim.setSettledAt(LocalDateTime.now());
        claim = claimRepository.save(claim);

        // Record Settlement Transaction
        InsuranceSettlementTransaction settlement = new InsuranceSettlementTransaction();
        settlement.setClaim(claim);
        settlement.setLoan(claim.getLoan());
        settlement.setSettlementAmount(request.getSettlementAmount());
        settlement.setSettlementDate(request.getSettlementDate());
        settlement.setInsurerReference(claim.getInsurerReference());
        settlement.setRecordedBy(user);
        settlement.setStatus(SettlementStatus.COMPLETED);
        settlementRepository.save(settlement);

        // Safely apply the payout to the loan outstanding balance through the FR5 financial engine
        loanService.applyInsuranceSettlement(claim.getLoan().getLoanId(), request.getSettlementAmount());

        auditService.logAction("INSURANCE_CLAIM", claim.getClaimId().toString(), "CLAIM_SETTLED", user.getId(), null, null);

        return mapToClaimResponse(claim);
    }

    @Override
    @Transactional
    public ShgGroupInsuranceResponse createShgGroupInsurance(ShgGroupInsuranceRequest request, String username) {
        JlgGroup group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        ShgGroupInsurance policy = new ShgGroupInsurance();
        policy.setGroup(group);
        policy.setMasterPolicyNumber("SHG-INS-" + System.currentTimeMillis());
        policy.setProviderName(request.getProviderName());
        policy.setCoveragePerMember(request.getCoveragePerMember());
        policy.setTotalPremium(request.getTotalPremium());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        policy.setStatus(PolicyStatus.ACTIVE);

        policy = shgPolicyRepository.save(policy);
        
        auditService.logAction("SHG_INSURANCE", policy.getPolicyId().toString(), "SHG_POLICY_CREATED", null, null, null);

        ShgGroupInsuranceResponse response = new ShgGroupInsuranceResponse();
        response.setPolicyId(policy.getPolicyId());
        response.setGroupId(policy.getGroup().getGroupId());
        response.setMasterPolicyNumber(policy.getMasterPolicyNumber());
        response.setProviderName(policy.getProviderName());
        response.setCoveragePerMember(policy.getCoveragePerMember());
        response.setTotalPremium(policy.getTotalPremium());
        response.setStartDate(policy.getStartDate());
        response.setEndDate(policy.getEndDate());
        response.setStatus(policy.getStatus());
        return response;
    }

    @Override
    @Transactional
    public InsurancePolicyResponse renewPolicy(UUID policyId, InsuranceRenewalRequest request, String username) {
        LoanInsurancePolicy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found"));
                
        if (policy.getStatus() != PolicyStatus.ACTIVE && policy.getStatus() != PolicyStatus.EXPIRED) {
             throw new IllegalStateException("Can only renew active or expired policies");
        }

        policy.setEndDate(request.getNewEndDate());
        policy.setStatus(PolicyStatus.RENEWED);
        // Note: For a real renewal we would charge the renewalPremium, but per SRS we track the extended date.
        policy = policyRepository.save(policy);

        auditService.logAction("INSURANCE_POLICY", policy.getPolicyId().toString(), "POLICY_RENEWED", null, null, null);

        return mapToPolicyResponse(policy);
    }

    @Override
    public InsuranceSummaryReportResponse getInsuranceSummaryReport() {
        BigDecimal totalCoverage = policyRepository.findAll().stream()
                .map(LoanInsurancePolicy::getCoverageAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal premiumCollected = policyRepository.findAll().stream()
                .map(p -> p.getPremiumAmount().add(p.getGstAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        // Add SHG premium
        premiumCollected = premiumCollected.add(shgPolicyRepository.findAll().stream()
                .map(ShgGroupInsurance::getTotalPremium)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        long pendingClaimsCount = claimRepository.findAll().stream()
                .filter(c -> c.getStatus() != ClaimStatus.SETTLED && c.getStatus() != ClaimStatus.REJECTED)
                .count();

        long settledClaimsCount = claimRepository.findByStatus(ClaimStatus.SETTLED).size();

        return new InsuranceSummaryReportResponse(totalCoverage, premiumCollected, pendingClaimsCount, settledClaimsCount);
    }

    @Override
    public List<InsurancePolicyResponse> getAllPolicies() {
        return policyRepository.findAll().stream()
                .map(this::mapToPolicyResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ShgGroupInsuranceResponse> getAllShgPolicies() {
        return shgPolicyRepository.findAll().stream()
                .map(policy -> {
                    ShgGroupInsuranceResponse response = new ShgGroupInsuranceResponse();
                    response.setPolicyId(policy.getPolicyId());
                    response.setGroupId(policy.getGroup().getGroupId());
                    response.setMasterPolicyNumber(policy.getMasterPolicyNumber());
                    response.setProviderName(policy.getProviderName());
                    response.setCoveragePerMember(policy.getCoveragePerMember());
                    response.setTotalPremium(policy.getTotalPremium());
                    response.setStartDate(policy.getStartDate());
                    response.setEndDate(policy.getEndDate());
                    response.setStatus(policy.getStatus());
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<InsuranceClaimResponse> getAllClaims() {
        return claimRepository.findAll().stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
    }

    private NomineeResponse mapToNomineeResponse(Nominee nominee) {
        NomineeResponse response = new NomineeResponse();
        response.setNomineeId(nominee.getNomineeId());
        response.setName(nominee.getName());
        response.setRelationship(nominee.getRelationship());
        response.setDateOfBirth(nominee.getDateOfBirth());
        response.setContactNumber(nominee.getContactNumber());
        return response;
    }

    private InsurancePolicyResponse mapToPolicyResponse(LoanInsurancePolicy policy) {
        InsurancePolicyResponse response = new InsurancePolicyResponse();
        response.setPolicyId(policy.getPolicyId());
        response.setLoanId(policy.getLoan().getLoanId());
        response.setCertificateNumber(policy.getCertificateNumber());
        response.setCoverageAmount(policy.getCoverageAmount());
        response.setPremiumAmount(policy.getPremiumAmount());
        response.setGstAmount(policy.getGstAmount());
        response.setStartDate(policy.getStartDate());
        response.setEndDate(policy.getEndDate());
        response.setStatus(policy.getStatus());
        return response;
    }

    private InsuranceClaimResponse mapToClaimResponse(InsuranceClaim claim) {
        InsuranceClaimResponse response = new InsuranceClaimResponse();
        response.setClaimId(claim.getClaimId());
        response.setLoanId(claim.getLoan().getLoanId());
        response.setBorrowerId(claim.getBorrower().getId());
        response.setDeathDate(claim.getDeathDate());
        response.setClaimAmount(claim.getClaimAmount());
        response.setInsurerReference(claim.getInsurerReference());
        response.setStatus(claim.getStatus());
        response.setSettlementAmount(claim.getSettlementAmount());
        response.setSettledAt(claim.getSettledAt());
        // Simple JSON parse for string array
        if (claim.getDocuments() != null) {
            String clean = claim.getDocuments().replace("[", "").replace("]", "").replace("\"", "");
            response.setDocuments(List.of(clean.split(",")));
        }
        return response;
    }
}
