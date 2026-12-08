package com.microfinance.lending.service;

import com.microfinance.lending.dto.RestructuringRequestDto;
import com.microfinance.lending.entity.RestructuringRequest;

import java.util.List;
import java.util.UUID;

public interface RestructuringService {
    RestructuringRequest submitRestructuringRequest(RestructuringRequestDto requestDto, String username);
    RestructuringRequest approveRestructuring(UUID requestId, String username);
    RestructuringRequest rejectRestructuring(UUID requestId, String username);
    List<RestructuringRequest> getLoanRestructuringRequests(UUID loanId);
}
