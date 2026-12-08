package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface FieldCollectionService {

    List<CollectionPlanResponse> getDailyCollectionSheet(UUID officerId, LocalDate date);

    List<CollectionPlanResponse> generateDailyCollectionSheet(UUID officerId, LocalDate date);

    FieldVisitResponse recordFieldVisit(FieldVisitRequest request, String username);

    void recordCollection(UUID planId, CollectionRecordRequest request, String username);

    void recordMissedCollection(UUID planId, MissedCollectionRequest request, String username);

    CashReconciliationResponse submitCashReconciliation(CashSubmissionRequest request, String username);

    CashReconciliationResponse verifyCashReconciliation(UUID reconciliationId, String username);

    CollectionSummaryResponse getCollectionSummary(UUID officerId, LocalDate date);
}
