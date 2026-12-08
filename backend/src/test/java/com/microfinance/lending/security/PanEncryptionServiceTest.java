package com.microfinance.lending.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PanEncryptionServiceTest {

    private final PanEncryptionService service = new PanEncryptionService("testsecretkeythatisatleast32byteslong");

    @Test
    void encryptAndDecrypt_shouldWorkCorrectly() {
        String pan = "ABCDE1234F";
        String encrypted = service.encrypt(pan);
        
        assertNotNull(encrypted);
        assertNotEquals(pan, encrypted);
        
        String decrypted = service.decrypt(encrypted);
        assertEquals(pan, decrypted);
    }

    @Test
    void encrypt_shouldReturnNullForNullInput() {
        assertNull(service.encrypt(null));
        assertNull(service.decrypt(null));
    }
}
