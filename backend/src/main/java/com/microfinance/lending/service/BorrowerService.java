package com.microfinance.lending.service;

import com.microfinance.lending.dto.BorrowerRegistrationRequest;
import com.microfinance.lending.dto.BorrowerResponse;

import java.util.UUID;

public interface BorrowerService {
    BorrowerResponse registerBorrower(BorrowerRegistrationRequest request);
    BorrowerResponse getBorrowerById(UUID id);
    void checkDuplicate(String aadhaar, String mobile, String pan);
    org.springframework.data.domain.Page<BorrowerResponse> searchBorrowers(String searchTerm, org.springframework.data.domain.Pageable pageable);
    BorrowerResponse updateBorrower(UUID id, com.microfinance.lending.dto.BorrowerUpdateRequest request);
    void deleteBorrower(UUID id);
}
