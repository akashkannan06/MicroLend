package com.microfinance.lending.service;

import com.microfinance.lending.dto.IncentiveSlabRequest;
import com.microfinance.lending.dto.IncentiveSlabResponse;
import com.microfinance.lending.dto.OfficerIncentiveResponse;

import java.util.List;
import java.util.UUID;

public interface IncentiveService {
    IncentiveSlabResponse createSlab(IncentiveSlabRequest request);
    List<IncentiveSlabResponse> getAllSlabs();
    List<OfficerIncentiveResponse> calculateIncentives(Integer month, Integer year);
    List<OfficerIncentiveResponse> getOfficerIncentives(UUID officerId);
}
