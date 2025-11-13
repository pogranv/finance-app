package org.example.repository;

import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
    }

    @Test
    void testSave() {
        User user = new User("testuser", "password123");
        userRepository.save(user);
        
        assertTrue(userRepository.existsByUsername("testuser"));
    }

    @Test
    void testFindByUsername() {
        User user = new User("testuser", "password123");
        userRepository.save(user);
        
        Optional<User> found = userRepository.findByUsername("testuser");
        assertTrue(found.isPresent());
        assertEquals("testuser", found.get().getUsername());
        assertEquals("password123", found.get().getPassword());
    }

    @Test
    void testFindByUsernameNotFound() {
        Optional<User> found = userRepository.findByUsername("nonexistent");
        assertFalse(found.isPresent());
    }

    @Test
    void testExistsByUsername() {
        assertFalse(userRepository.existsByUsername("testuser"));
        
        User user = new User("testuser", "password123");
        userRepository.save(user);
        
        assertTrue(userRepository.existsByUsername("testuser"));
    }

    @Test
    void testFindAll() {
        userRepository.save(new User("user1", "pass1"));
        userRepository.save(new User("user2", "pass2"));
        
        Map<String, User> all = userRepository.findAll();
        assertEquals(2, all.size());
        assertTrue(all.containsKey("user1"));
        assertTrue(all.containsKey("user2"));
    }

    @Test
    void testSaveOverwritesExisting() {
        User user1 = new User("testuser", "password1");
        userRepository.save(user1);
        
        User user2 = new User("testuser", "password2");
        userRepository.save(user2);
        
        Optional<User> found = userRepository.findByUsername("testuser");
        assertTrue(found.isPresent());
        assertEquals("password2", found.get().getPassword());
    }
}

