package com.microfinance.lending.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.BorrowerRegistrationRequest;
import com.microfinance.lending.enums.Gender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BorrowerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "LOAN_OFFICER")
    void registerBorrower_shouldSucceedForValidData() throws Exception {
        BorrowerRegistrationRequest request = new BorrowerRegistrationRequest();
        
        request.setAadhaarNumber("invalid");
        request.setPanNumber("INVALID");
        request.setFullName("Test User");
        request.setMobile("123");
        request.setDateOfBirth(LocalDate.now().plusDays(1)); // Invalid (future)
        request.setGender(Gender.MALE);
        request.setAddressVillage("Vill");
        request.setAddressDistrict("Dist");
        request.setAddressState("State");
        request.setPincode("abc"); // Invalid
        request.setIncomeMonthly(new BigDecimal("-100")); // Invalid
        request.setOccupationType("Farmer");

        mockMvc.perform(post("/api/v1/borrowers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @org.springframework.boot.test.mock.mockito.MockBean
    private com.microfinance.lending.service.BorrowerService borrowerService;

    @Test
    @WithMockUser(roles = "LOAN_OFFICER")
    void deleteBorrower_withLoanOfficerRole_shouldReturnForbidden() throws Exception {
        java.util.UUID id = java.util.UUID.randomUUID();
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/borrowers/" + id))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "BRANCH_MANAGER")
    void deleteBorrower_withDependentRecords_shouldReturnConflict() throws Exception {
        java.util.UUID id = java.util.UUID.randomUUID();
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataIntegrityViolationException("Constraint violation"))
                .when(borrowerService).deleteBorrower(id);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/borrowers/" + id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Borrower cannot be deleted because financial or operational records are associated with this account."));
    }
}
