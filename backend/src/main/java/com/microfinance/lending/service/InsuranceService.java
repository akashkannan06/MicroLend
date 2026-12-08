package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.LoanInsurancePolicy;
import java.util.List;
import java.util.UUID;

public interface InsuranceService {
    NomineeResponse registerNominee(UUID borrowerId, NomineeRequest request);
    List<NomineeResponse> getNominees(UUID borrowerId);

    LoanInsurancePolicy generatePolicyForLoan(Loan loan);
    InsurancePolicyResponse getPolicyByLoanId(UUID loanId);

    InsuranceClaimResponse initiateClaim(ClaimInitiationRequest request, String username);
    InsuranceClaimResponse updateClaimStatus(UUID claimId, ClaimStatusUpdateRequest request, String username);
    InsuranceClaimResponse settleClaim(UUID claimId, ClaimSettlementRequest request, String username);

    ShgGroupInsuranceResponse createShgGroupInsurance(ShgGroupInsuranceRequest request, String username);
    InsurancePolicyResponse renewPolicy(UUID policyId, InsuranceRenewalRequest request, String username);

    InsuranceSummaryReportResponse getInsuranceSummaryReport();

    List<InsurancePolicyResponse> getAllPolicies();
    List<ShgGroupInsuranceResponse> getAllShgPolicies();
    List<InsuranceClaimResponse> getAllClaims();
}
