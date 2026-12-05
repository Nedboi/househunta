package com.househunt.ai;

import com.househunt.service.ai.security.AesEncryptionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AI Gateway Encryption Tests")
class AesEncryptionServiceTest {

    @Test
    @DisplayName("encrypt then decrypt returns original plaintext")
    void encryptDecryptRoundtrip() {
        AesEncryptionService service = new AesEncryptionService(
                AesEncryptionService.generateKey(), "test-jwt-secret");
        String secret = "sk-live-super-secret-api-key-12345";
        String encrypted = service.encrypt(secret);
        assertNotNull(encrypted);
        assertNotEquals(secret, encrypted, "Encrypted value must differ from plaintext");
        assertEquals(secret, service.decrypt(encrypted));
    }

    @Test
    @DisplayName("decrypt of null returns null")
    void decryptNullReturnsNull() {
        AesEncryptionService service = new AesEncryptionService(
                AesEncryptionService.generateKey(), "test-jwt-secret");
        assertNull(service.decrypt(null));
        assertNull(service.encrypt(null));
    }

    @Test
    @DisplayName("different keys produce different ciphertext")
    void differentKeysDifferentCiphertext() {
        String secret = "same-secret";
        AesEncryptionService s1 = new AesEncryptionService(AesEncryptionService.generateKey(), "k1");
        AesEncryptionService s2 = new AesEncryptionService(AesEncryptionService.generateKey(), "k2");
        String e1 = s1.encrypt(secret);
        String e2 = s2.encrypt(secret);
        assertNotEquals(e1, e2);
        assertEquals(secret, s1.decrypt(e1));
    }

    @Test
    @DisplayName("generateKey produces valid 32-byte base64 key")
    void generateKeyValid() {
        String key = AesEncryptionService.generateKey();
        byte[] decoded = java.util.Base64.getDecoder().decode(key);
        assertEquals(32, decoded.length);
        AesEncryptionService service = new AesEncryptionService(key, "jwt");
        assertEquals("hello", service.decrypt(service.encrypt("hello")));
    }
}
