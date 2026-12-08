package com.microfinance.lending.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.CreateJlgRequest;
import com.microfinance.lending.dto.JlgResponse;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.service.JlgService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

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
class JlgControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JlgService jlgService;

    @Test
    @WithMockUser(username = "officer1", roles = {"LOAN_OFFICER"})
    void createJlg_validRequest_returnsCreated() throws Exception {
        CreateJlgRequest request = new CreateJlgRequest();
        request.setGroupName("Test Group");
        request.setGroupType(GroupType.JLG);
        request.setBranchId(UUID.randomUUID());

        JlgResponse response = new JlgResponse();
        response.setGroupId(UUID.randomUUID());
        response.setGroupName("Test Group");

        when(jlgService.createJlg(any(CreateJlgRequest.class), eq("officer1"))).thenReturn(response);

        mockMvc.perform(post("/api/v1/jlg")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.groupName").value("Test Group"));
    }

    @Test
    @WithMockUser(username = "borrower1", roles = {"BORROWER"})
    void createJlg_unauthorizedRole_returnsForbidden() throws Exception {
        CreateJlgRequest request = new CreateJlgRequest();
        request.setGroupName("Test Group");
        request.setGroupType(GroupType.JLG);
        request.setBranchId(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/jlg")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
