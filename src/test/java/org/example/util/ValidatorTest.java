package org.example.util;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @Test
    void testIsValidUsername() {
        assertTrue(Validator.isValidUsername("testuser"));
        assertTrue(Validator.isValidUsername("user123"));
        assertTrue(Validator.isValidUsername("user_name"));
        assertTrue(Validator.isValidUsername("abc"));
        assertTrue(Validator.isValidUsername("a".repeat(20)));
        
        assertFalse(Validator.isValidUsername("ab"));
        assertFalse(Validator.isValidUsername(""));
        assertFalse(Validator.isValidUsername(null));
        assertFalse(Validator.isValidUsername("user@name"));
        assertFalse(Validator.isValidUsername("user-name"));
        assertFalse(Validator.isValidUsername("a".repeat(21)));
    }

    @Test
    void testIsValidPassword() {
        assertTrue(Validator.isValidPassword("abc"));
        assertTrue(Validator.isValidPassword("password123"));
        assertTrue(Validator.isValidPassword("a".repeat(100)));
        
        assertFalse(Validator.isValidPassword("ab"));
        assertFalse(Validator.isValidPassword(""));
        assertFalse(Validator.isValidPassword(null));
    }

    @Test
    void testIsValidAmount() {
        assertTrue(Validator.isValidAmount("100"));
        assertTrue(Validator.isValidAmount("1"));
        assertTrue(Validator.isValidAmount("999999"));
        
        assertFalse(Validator.isValidAmount("0"));
        assertFalse(Validator.isValidAmount("-100"));
        assertFalse(Validator.isValidAmount(""));
        assertFalse(Validator.isValidAmount(null));
        assertFalse(Validator.isValidAmount("abc"));
        assertFalse(Validator.isValidAmount("12.5"));
    }

    @Test
    void testParseAmount() {
        assertEquals(Optional.of(100), Validator.parseAmount("100"));
        assertEquals(Optional.of(1), Validator.parseAmount("1"));
        assertEquals(Optional.of(999999), Validator.parseAmount("999999"));
        
        assertEquals(Optional.empty(), Validator.parseAmount("0"));
        assertEquals(Optional.empty(), Validator.parseAmount("-100"));
        assertEquals(Optional.empty(), Validator.parseAmount(""));
        assertEquals(Optional.empty(), Validator.parseAmount(null));
        assertEquals(Optional.empty(), Validator.parseAmount("abc"));
        assertEquals(Optional.empty(), Validator.parseAmount("12.5"));
    }

    @Test
    void testIsValidCategory() {
        assertTrue(Validator.isValidCategory("Еда"));
        assertTrue(Validator.isValidCategory("Транспорт"));
        assertTrue(Validator.isValidCategory("a"));
        assertTrue(Validator.isValidCategory("Категория с пробелами"));
        
        assertFalse(Validator.isValidCategory(""));
        assertFalse(Validator.isValidCategory("   "));
        assertFalse(Validator.isValidCategory(null));
    }
}

