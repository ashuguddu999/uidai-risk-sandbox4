package com.uidai.risk.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AadhaarMaskerTest {

    @Test
    void mask_validAadhaar_returnsMasked() {
        assertEquals("XXXX-XXXX-9012", AadhaarMasker.mask("123456789012"));
        assertEquals("XXXX-XXXX-9012", AadhaarMasker.mask("1234-5678-9012"));
        assertEquals("XXXX-XXXX-9012", AadhaarMasker.mask("1234 5678 9012"));
    }

    @Test
    void mask_null_returnsNull() {
        assertNull(AadhaarMasker.mask(null));
    }

    @Test
    void mask_invalidLength_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> AadhaarMasker.mask("12345"));
        assertThrows(IllegalArgumentException.class, () -> AadhaarMasker.mask("1234567890123"));
        assertThrows(IllegalArgumentException.class, () -> AadhaarMasker.mask(""));
    }
}