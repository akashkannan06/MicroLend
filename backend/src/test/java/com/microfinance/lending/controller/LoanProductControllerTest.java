package com.microfinance.lending.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.CreateLoanProductRequest;
import com.microfinance.lending.enums.InterestMethod;
import com.microfinance.lending.enums.RepaymentFrequency;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoanProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_shouldSucceedForAdmin() throws Exception {
        CreateLoanProductRequest request = new CreateLoanProductRequest();
        request.setProductCode("TEST-001");
        request.setProductName("Test Product");
        request.setMinAmount(new BigDecimal("10000"));
        request.setMaxAmount(new BigDecimal("50000"));
        request.setInterestRate(new BigDecimal("22.5"));
        request.setInterestMethod(InterestMethod.REDUCING);
        request.setTenureMonthsOptions(List.of(12, 24));
        request.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
        request.setProcessingFeePct(new BigDecimal("2"));
        request.setInsurancePremiumPct(new BigDecimal("1"));

        mockMvc.perform(post("/api/v1/loan-products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productCode").value("TEST-001"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @WithMockUser(roles = "BORROWER")
    void createProduct_shouldFailForBorrower() throws Exception {
        CreateLoanProductRequest request = new CreateLoanProductRequest();
        request.setProductCode("TEST-002");
        request.setProductName("Test Product 2");
        request.setMinAmount(new BigDecimal("10000"));
        request.setMaxAmount(new BigDecimal("50000"));
        request.setInterestRate(new BigDecimal("22.5"));
        request.setInterestMethod(InterestMethod.REDUCING);
        request.setTenureMonthsOptions(List.of(12, 24));
        request.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
        request.setProcessingFeePct(new BigDecimal("2"));
        request.setInsurancePremiumPct(new BigDecimal("1"));
        
        mockMvc.perform(post("/api/v1/loan-products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_shouldValidateAmount() throws Exception {
        CreateLoanProductRequest request = new CreateLoanProductRequest();
        // Missing fields to trigger @Valid exceptions
        request.setProductCode("TEST-003");

        mockMvc.perform(post("/api/v1/loan-products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "LOAN_OFFICER")
    void listProducts_shouldSucceedForOfficer() throws Exception {
        mockMvc.perform(get("/api/v1/loan-products"))
                .andExpect(status().isOk());
    }
}
