package com.microfinance.lending.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.CreateApplicationRequest;
import com.microfinance.lending.dto.LoanApplicationResponse;
import com.microfinance.lending.service.LoanApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoanApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoanApplicationService loanApplicationService;

    @Test
    @WithMockUser(username = "officer1", roles = {"LOAN_OFFICER"})
    void createApplication_validRequest_returnsCreated() throws Exception {
        CreateApplicationRequest request = new CreateApplicationRequest();
        request.setBorrowerId(UUID.randomUUID());
        request.setProductId(UUID.randomUUID());
        request.setBranchId(UUID.randomUUID());
        request.setAppliedAmount(new BigDecimal("15000.00"));
        request.setTenureMonths(12);
        request.setPurpose("Agriculture");

        LoanApplicationResponse response = new LoanApplicationResponse();
        response.setApplicationNumber("APP-12345");
        response.setAppliedAmount(new BigDecimal("15000.00"));

        when(loanApplicationService.createApplication(any(CreateApplicationRequest.class), eq("officer1"))).thenReturn(response);

        mockMvc.perform(post("/api/v1/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationNumber").value("APP-12345"));
    }

    @Test
    @WithMockUser(username = "borrower1", roles = {"BORROWER"})
    void createApplication_unauthorizedRole_returnsForbidden() throws Exception {
        CreateApplicationRequest request = new CreateApplicationRequest();
        request.setBorrowerId(UUID.randomUUID());
        request.setProductId(UUID.randomUUID());
        request.setBranchId(UUID.randomUUID());
        request.setAppliedAmount(new BigDecimal("15000.00"));
        request.setTenureMonths(12);
        request.setPurpose("Agriculture");

        mockMvc.perform(post("/api/v1/loan-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
