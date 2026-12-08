package com.microfinance.lending.service;

import com.microfinance.lending.dto.CreateLoanProductRequest;
import com.microfinance.lending.dto.LoanProductResponse;
import com.microfinance.lending.dto.UpdateLoanProductRequest;
import com.microfinance.lending.entity.LoanProduct;
import com.microfinance.lending.enums.InterestMethod;
import com.microfinance.lending.enums.RepaymentFrequency;
import com.microfinance.lending.exception.DuplicateResourceException;
import com.microfinance.lending.exception.InvalidProductConfigurationException;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.LoanProductRepository;
import com.microfinance.lending.service.impl.LoanProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanProductServiceTest {

    @Mock
    private LoanProductRepository loanProductRepository;

    @Mock
    private AuditService auditService;

    private ObjectMapper objectMapper = new ObjectMapper();

    private LoanProductServiceImpl loanProductService;

    private CreateLoanProductRequest createRequest;

    @BeforeEach
    void setUp() {
        loanProductService = new LoanProductServiceImpl(loanProductRepository, auditService, objectMapper);
        createRequest = new CreateLoanProductRequest();
        createRequest.setProductCode("JLG-001");
        createRequest.setProductName("Joint Liability Group Loan");
        createRequest.setMinAmount(new BigDecimal("10000.00"));
        createRequest.setMaxAmount(new BigDecimal("50000.00"));
        createRequest.setInterestRate(new BigDecimal("22.0"));
        createRequest.setInterestMethod(InterestMethod.REDUCING);
        createRequest.setTenureMonthsOptions(List.of(12, 18, 24));
        createRequest.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
        createRequest.setProcessingFeePct(new BigDecimal("2.0"));
        createRequest.setInsurancePremiumPct(new BigDecimal("1.5"));
    }

    @Test
    void createProduct_shouldSucceed() {
        when(loanProductRepository.findActiveByProductCode(anyString())).thenReturn(Optional.empty());
        when(loanProductRepository.findLatestByProductCode(anyString())).thenReturn(Optional.empty());
        when(loanProductRepository.save(any(LoanProduct.class))).thenAnswer(invocation -> {
            LoanProduct lp = invocation.getArgument(0);
            lp.setProductId(UUID.randomUUID());
            return lp;
        });

        LoanProductResponse response = loanProductService.createProduct(createRequest);

        assertNotNull(response.getProductId());
        assertEquals("JLG-001", response.getProductCode());
        assertEquals(1, response.getVersion());
        assertTrue(response.getIsActive());

        verify(auditService, times(1)).logAction(eq("LoanProduct"), anyString(), eq("CREATE"), any(), any());
    }

    @Test
    void createProduct_shouldThrowIfMinAmountGreaterThanMaxAmount() {
        createRequest.setMinAmount(new BigDecimal("60000.00"));
        
        assertThrows(InvalidProductConfigurationException.class, () -> loanProductService.createProduct(createRequest));
    }

    @Test
    void createProduct_shouldThrowIfActiveCodeExists() {
        when(loanProductRepository.findActiveByProductCode("JLG-001")).thenReturn(Optional.of(new LoanProduct()));
        
        assertThrows(DuplicateResourceException.class, () -> loanProductService.createProduct(createRequest));
    }

    @Test
    void updateProduct_shouldCreateNewVersionAndDeactivateOld() {
        UUID productId = UUID.randomUUID();
        LoanProduct existingProduct = new LoanProduct();
        existingProduct.setProductId(productId);
        existingProduct.setProductCode("JLG-001");
        existingProduct.setVersion(1);
        existingProduct.setIsActive(true);

        UpdateLoanProductRequest updateRequest = new UpdateLoanProductRequest();
        updateRequest.setProductName("Updated Name");
        updateRequest.setMinAmount(new BigDecimal("15000.00"));
        updateRequest.setMaxAmount(new BigDecimal("50000.00"));
        updateRequest.setInterestRate(new BigDecimal("21.0"));
        updateRequest.setInterestMethod(InterestMethod.REDUCING);
        updateRequest.setTenureMonthsOptions(List.of(12, 18, 24));
        updateRequest.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
        updateRequest.setProcessingFeePct(new BigDecimal("2.0"));
        updateRequest.setInsurancePremiumPct(new BigDecimal("1.5"));

        when(loanProductRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(loanProductRepository.save(any(LoanProduct.class))).thenAnswer(invocation -> {
            LoanProduct lp = invocation.getArgument(0);
            if (lp.getProductId() == null) {
                lp.setProductId(UUID.randomUUID());
            }
            return lp;
        });

        LoanProductResponse response = loanProductService.updateProduct(productId, updateRequest);

        // Verify the old one was deactivated
        assertFalse(existingProduct.getIsActive());
        
        // Verify the new one has version 2
        assertEquals(2, response.getVersion());
        assertTrue(response.getIsActive());
        assertEquals("Updated Name", response.getProductName());

        verify(loanProductRepository, times(2)).save(any(LoanProduct.class));
    }

    @Test
    void updateProduct_shouldThrowIfInactive() {
        UUID productId = UUID.randomUUID();
        LoanProduct existingProduct = new LoanProduct();
        existingProduct.setProductId(productId);
        existingProduct.setProductCode("JLG-001");
        existingProduct.setVersion(1);
        existingProduct.setIsActive(false);

        UpdateLoanProductRequest updateRequest = new UpdateLoanProductRequest();
        updateRequest.setMinAmount(new BigDecimal("10000.00"));
        updateRequest.setMaxAmount(new BigDecimal("50000.00"));

        when(loanProductRepository.findById(productId)).thenReturn(Optional.of(existingProduct));

        assertThrows(InvalidProductConfigurationException.class, () -> loanProductService.updateProduct(productId, updateRequest));
    }

    @Test
    void deactivateProduct_shouldSucceed() {
        UUID productId = UUID.randomUUID();
        LoanProduct existingProduct = new LoanProduct();
        existingProduct.setProductId(productId);
        existingProduct.setProductCode("JLG-001");
        existingProduct.setIsActive(true);

        when(loanProductRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(loanProductRepository.save(any(LoanProduct.class))).thenReturn(existingProduct);

        LoanProductResponse response = loanProductService.deactivateProduct(productId);
        
        assertFalse(response.getIsActive());
    }
}
