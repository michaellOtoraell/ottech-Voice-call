package com.ottech.call.shared.helper;

import com.ottech.call.shared.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsernameRulesTest {

    @Test
    void acceptsValidNames() {
        assertTrue(UsernameRules.isValid("alice"));
        assertTrue(UsernameRules.isValid("Bob_1.x-y"));
    }

    @Test
    void rejectsInvalidNames() {
        assertFalse(UsernameRules.isValid(null));
        assertFalse(UsernameRules.isValid("a"));
        assertFalse(UsernameRules.isValid("has space"));
        assertFalse(UsernameRules.isValid("x".repeat(31)));
    }

    @Test
    void normalizesToLowerCase() {
        assertEquals("alice", UsernameRules.require("  Alice "));
    }

    @Test
    void requireThrowsOnInvalid() {
        assertThrows(BadRequestException.class, () -> UsernameRules.require("!"));
    }
}
