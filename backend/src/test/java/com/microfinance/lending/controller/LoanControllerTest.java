package com.microfinance.lending.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.CreateLoanRequest;
import com.microfinance.lending.dto.LoanResponse;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.service.LoanService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoanService loanService;

    @Test
    @WithMockUser(username = "officer1", roles = {"LOAN_OFFICER"})
    void createLoan_validRequest_returnsCreated() throws Exception {
        CreateLoanRequest request = new CreateLoanRequest();
        request.setApplicationId(UUID.randomUUID());

        LoanResponse response = new LoanResponse();
        response.setLoanNumber("LN-12345");
        response.setPrincipalAmount(new BigDecimal("10000.00"));
        response.setLoanStatus(LoanStatus.ACTIVE);

        when(loanService.createLoan(any(CreateLoanRequest.class), eq("officer1"))).thenReturn(response);

        mockMvc.perform(post("/api/v1/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loanNumber").value("LN-12345"))
                .andExpect(jsonPath("$.loanStatus").value("ACTIVE"));
    }

    @Test
    @WithMockUser(username = "borrower1", roles = {"BORROWER"})
    void createLoan_borrowerRole_returnsForbidden() throws Exception {
        CreateLoanRequest request = new CreateLoanRequest();
        request.setApplicationId(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "borrower1", roles = {"BORROWER"})
    void foreclose_borrowerRole_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/loans/" + UUID.randomUUID() + "/foreclose")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"transactionRef\":\"TXN-FC-001\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LOAN_OFFICER"})
    void approveWaiver_officerRole_returnsForbidden() throws Exception {
        // Only BRANCH_MANAGER or ADMIN can approve waivers
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/v1/loans/" + UUID.randomUUID() + "/interest-waiver/approve")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
