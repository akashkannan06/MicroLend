package com.microfinance.lending.controller;

import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.Role;
import com.microfinance.lending.security.JwtService;
import com.microfinance.lending.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityTestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void getMe_withValidToken_returnsOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(UUID.randomUUID());
        mockUser.setUsername("testadmin");
        mockUser.setPasswordHash(passwordEncoder.encode("password"));
        mockUser.setName("Test Admin");
        mockUser.setRole(Role.ADMIN);
        mockUser.setActive(true);
        userRepository.save(mockUser);
        
        String token = jwtService.generateToken(mockUser);

        mockMvc.perform(get("/api/v1/security/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testadmin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void getMe_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/security/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getMe_withInvalidToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/security/me")
                .header("Authorization", "Bearer invalid.token.string"))
                .andExpect(status().isUnauthorized());
    }
}
