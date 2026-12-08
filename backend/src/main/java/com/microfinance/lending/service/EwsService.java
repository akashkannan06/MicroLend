package com.microfinance.lending.service;

import com.microfinance.lending.entity.EwsScore;

import java.util.UUID;

public interface EwsService {
    EwsScore calculateEwsScore(UUID loanId);
    EwsScore getEwsScore(UUID loanId);
}
