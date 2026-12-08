package com.microfinance.lending.service;

import com.microfinance.lending.dto.CreateApplicationRequest;
import com.microfinance.lending.dto.LoanApplicationResponse;
import com.microfinance.lending.dto.OfficerRecommendationRequest;
import com.microfinance.lending.dto.ReviewApplicationRequest;
import com.microfinance.lending.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LoanApplicationService {

    LoanApplicationResponse createApplication(CreateApplicationRequest request, String username);

    LoanApplicationResponse getApplication(UUID applicationId);

    Page<LoanApplicationResponse> searchApplications(UUID branchId, UUID borrowerId, ApplicationStatus status, Pageable pageable);

    void submitApplication(UUID applicationId, String username);

    void addRecommendation(UUID applicationId, OfficerRecommendationRequest request, String username);

    void reviewApplication(UUID applicationId, ReviewApplicationRequest request, String username);

    void simulateESign(UUID applicationId, String username);
}
