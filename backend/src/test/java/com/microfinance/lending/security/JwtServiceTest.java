package com.microfinance.lending.security;

import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // Set the secret key using reflection since it's normally injected via @Value
        ReflectionTestUtils.setField(jwtService, "secretKey", "testSecretKeyWhichNeedsToBeVeryLongForHS512AlgorithmToWorkProperlyInTests");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", 86400000L);

        testUser = new User();
        testUser.setUsername("jwtuser");
        testUser.setRole(Role.BORROWER);
        testUser.setActive(true);
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtService.generateToken(testUser);
        assertNotNull(token);

        String extractedUsername = jwtService.extractUsername(token);
        assertEquals("jwtuser", extractedUsername);

        assertTrue(jwtService.isTokenValid(token, testUser));
    }

    @Test
    void validateToken_invalidUser_returnsFalse() {
        String token = jwtService.generateToken(testUser);
        
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        
        assertFalse(jwtService.isTokenValid(token, otherUser));
    }

    @Test
    void generateRefreshToken() {
        String refreshToken = jwtService.generateRefreshToken(testUser);
        assertNotNull(refreshToken);
        assertEquals("jwtuser", jwtService.extractUsername(refreshToken));
        assertTrue(jwtService.isTokenValid(refreshToken, testUser));
    }
}
