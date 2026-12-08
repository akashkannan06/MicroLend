package com.microfinance.lending.service;

import com.microfinance.lending.dto.IncentiveSlabRequest;
import com.microfinance.lending.repository.IncentiveSlabRepository;
import com.microfinance.lending.repository.LoanOfficerTargetRepository;
import com.microfinance.lending.repository.OfficerIncentiveRepository;
import com.microfinance.lending.service.impl.IncentiveServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class IncentiveServiceTest {

    private IncentiveServiceImpl incentiveService;
    private IncentiveSlabRepository slabRepository;

    @BeforeEach
    void setUp() {
        slabRepository = Mockito.mock(IncentiveSlabRepository.class);
        OfficerIncentiveRepository incRepo = Mockito.mock(OfficerIncentiveRepository.class);
        LoanOfficerTargetRepository targetRepo = Mockito.mock(LoanOfficerTargetRepository.class);
        AuditService auditService = Mockito.mock(AuditService.class);
        
        incentiveService = new IncentiveServiceImpl(slabRepository, incRepo, targetRepo, auditService);
    }

    @Test
    void testCreateSlab_MinGreaterThanMax_ThrowsException() {
        IncentiveSlabRequest req = new IncentiveSlabRequest();
        req.setMinAchievementPercent(BigDecimal.valueOf(100));
        req.setMaxAchievementPercent(BigDecimal.valueOf(50));
        req.setIncentiveAmount(BigDecimal.valueOf(1000));
        
        assertThrows(IllegalArgumentException.class, () -> incentiveService.createSlab(req));
    }

    @Test
    void testCreateSlab_NegativePercent_ThrowsException() {
        IncentiveSlabRequest req = new IncentiveSlabRequest();
        req.setMinAchievementPercent(BigDecimal.valueOf(-10));
        req.setMaxAchievementPercent(BigDecimal.valueOf(50));
        req.setIncentiveAmount(BigDecimal.valueOf(1000));
        
        assertThrows(IllegalArgumentException.class, () -> incentiveService.createSlab(req));
    }
}
