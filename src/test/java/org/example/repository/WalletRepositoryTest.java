package org.example.repository;

import org.example.model.Wallet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class WalletRepositoryTest {
    private WalletRepository walletRepository;

    @BeforeEach
    void setUp() {
        walletRepository = new WalletRepository();
    }

    @Test
    void testSave() {
        Wallet wallet = new Wallet("testuser");
        walletRepository.save(wallet);
        
        assertTrue(walletRepository.existsByUsername("testuser"));
    }

    @Test
    void testFindByUsername() {
        Wallet wallet = new Wallet("testuser");
        walletRepository.save(wallet);
        
        Optional<Wallet> found = walletRepository.findByUsername("testuser");
        assertTrue(found.isPresent());
        assertEquals("testuser", found.get().getUsername());
    }

    @Test
    void testFindByUsernameNotFound() {
        Optional<Wallet> found = walletRepository.findByUsername("nonexistent");
        assertFalse(found.isPresent());
    }

    @Test
    void testGetOrCreate() {
        Wallet wallet1 = walletRepository.getOrCreate("testuser");
        assertNotNull(wallet1);
        assertEquals("testuser", wallet1.getUsername());
        
        Wallet wallet2 = walletRepository.getOrCreate("testuser");
        assertSame(wallet1, wallet2);
    }

    @Test
    void testGetOrCreateDifferentUsers() {
        Wallet wallet1 = walletRepository.getOrCreate("user1");
        Wallet wallet2 = walletRepository.getOrCreate("user2");
        
        assertNotSame(wallet1, wallet2);
        assertEquals("user1", wallet1.getUsername());
        assertEquals("user2", wallet2.getUsername());
    }

    @Test
    void testExistsByUsername() {
        assertFalse(walletRepository.existsByUsername("testuser"));
        
        Wallet wallet = new Wallet("testuser");
        walletRepository.save(wallet);
        
        assertTrue(walletRepository.existsByUsername("testuser"));
    }

    @Test
    void testFindAll() {
        walletRepository.save(new Wallet("user1"));
        walletRepository.save(new Wallet("user2"));
        
        Map<String, Wallet> all = walletRepository.findAll();
        assertEquals(2, all.size());
        assertTrue(all.containsKey("user1"));
        assertTrue(all.containsKey("user2"));
    }
}

