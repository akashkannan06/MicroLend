package com.microfinance.lending.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AadhaarHashingServiceTest {

    private final AadhaarHashingService service = new AadhaarHashingService();

    @Test
    void hashAadhaar_shouldReturnSha256Hash() {
        String aadhaar = "123456789012";
        String hash1 = service.hashAadhaar(aadhaar);
        String hash2 = service.hashAadhaar(aadhaar);
        
        assertNotNull(hash1);
        assertEquals(64, hash1.length());
        assertEquals(hash1, hash2); // Same input should produce same hash
    }

    @Test
    void hashAadhaar_shouldReturnNullForNullInput() {
        assertNull(service.hashAadhaar(null));
    }
}
