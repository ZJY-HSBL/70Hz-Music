package com.example.musicserver.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordServiceTest {
    private final PasswordService service = new PasswordService();

    @Test
    void newPasswordsAreHashedAndOldAccountsStillWork() {
        String encoded = service.encode("sample-password");
        assertNotEquals("sample-password", encoded);
        assertTrue(service.matches("sample-password", encoded));
        assertFalse(service.matches("incorrect", encoded));
        assertTrue(service.matches("old-account", "old-account"));
        assertFalse(service.matches("", ""));
    }

    @Test
    void rejectsBlankAndOverlongInput() {
        assertThrows(IllegalArgumentException.class, () -> service.encode(" "));
        assertThrows(IllegalArgumentException.class, () -> service.encode("音".repeat(25)));
    }
}
