package org.example.service;

import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {
    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        userService = new UserService(userRepository);
    }

    @Test
    void testRegisterValidUser() {
        assertDoesNotThrow(() -> userService.register("testuser", "password123"));
        assertTrue(userRepository.existsByUsername("testuser"));
    }

    @Test
    void testRegisterInvalidUsername() {
        assertThrows(IllegalArgumentException.class, () -> userService.register("ab", "password123"));
        assertThrows(IllegalArgumentException.class, () -> userService.register("", "password123"));
        assertThrows(IllegalArgumentException.class, () -> userService.register("user@name", "password123"));
    }

    @Test
    void testRegisterInvalidPassword() {
        assertThrows(IllegalArgumentException.class, () -> userService.register("testuser", "ab"));
        assertThrows(IllegalArgumentException.class, () -> userService.register("testuser", ""));
    }

    @Test
    void testRegisterDuplicateUser() {
        userService.register("testuser", "password123");
        assertThrows(IllegalArgumentException.class, () -> userService.register("testuser", "password123"));
    }

    @Test
    void testLoginValidUser() {
        userService.register("testuser", "password123");
        assertDoesNotThrow(() -> userService.login("testuser", "password123"));
        assertTrue(userService.isAuthenticated());
        assertEquals("testuser", userService.getCurrentUser().get().getUsername());
    }

    @Test
    void testLoginInvalidUsername() {
        assertThrows(IllegalArgumentException.class, () -> userService.login("nonexistent", "password123"));
    }

    @Test
    void testLoginInvalidPassword() {
        userService.register("testuser", "password123");
        assertThrows(IllegalArgumentException.class, () -> userService.login("testuser", "wrongpassword"));
    }

    @Test
    void testLoginEmptyCredentials() {
        assertThrows(IllegalArgumentException.class, () -> userService.login("", "password"));
        assertThrows(IllegalArgumentException.class, () -> userService.login("user", ""));
    }

    @Test
    void testLogout() {
        userService.register("testuser", "password123");
        userService.login("testuser", "password123");
        assertTrue(userService.isAuthenticated());
        
        userService.logout();
        assertFalse(userService.isAuthenticated());
        assertTrue(userService.getCurrentUser().isEmpty());
    }

    @Test
    void testGetCurrentUserOrThrow() {
        assertThrows(IllegalStateException.class, () -> userService.getCurrentUserOrThrow());
        
        userService.register("testuser", "password123");
        userService.login("testuser", "password123");
        assertDoesNotThrow(() -> userService.getCurrentUserOrThrow());
    }
}

