package org.example.service;

import org.example.model.Budget;
import org.example.model.Category;
import org.example.model.Transaction;
import org.example.model.Wallet;
import org.example.repository.WalletRepository;
import org.example.util.FileManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class WalletServiceTest {
    private WalletRepository walletRepository;
    private FileManager fileManager;
    private WalletService walletService;
    private String username;

    @BeforeEach
    void setUp() {
        walletRepository = new WalletRepository();
        fileManager = new FileManager();
        walletService = new WalletService(walletRepository, fileManager);
        username = "testuser";
    }

    @Test
    void testGetOrCreateWallet() {
        // Используем уникальное имя, чтобы избежать загрузки данных из файла
        String uniqueUsername = "testuser_" + System.currentTimeMillis();
        Wallet wallet = walletService.getOrCreateWallet(uniqueUsername);
        
        assertNotNull(wallet);
        assertEquals(uniqueUsername, wallet.getUsername());
        // Кошелек может быть не пустым, если данные загружены из файла
        // Главное - что кошелек создан и привязан к пользователю
    }

    @Test
    void testGetOrCreateWalletReturnsSameInstance() {
        Wallet wallet1 = walletService.getOrCreateWallet(username);
        Wallet wallet2 = walletService.getOrCreateWallet(username);
        
        assertSame(wallet1, wallet2);
    }

    @Test
    void testGetWallet() {
        walletService.getOrCreateWallet(username);
        Optional<Wallet> wallet = walletService.getWallet(username);
        
        assertTrue(wallet.isPresent());
        assertEquals(username, wallet.get().getUsername());
    }

    @Test
    void testGetWalletNotFound() {
        Optional<Wallet> wallet = walletService.getWallet("nonexistent");
        assertFalse(wallet.isPresent());
    }

    @Test
    void testSaveWallet() {
        Wallet wallet = walletService.getOrCreateWallet(username);
        wallet.addTransaction(new Transaction("Еда", 500, Transaction.TransactionType.EXPENSE, username));
        wallet.addCategory(new Category("Еда", username));
        wallet.addOrUpdateBudget(new Budget("Еда", 4000, username));
        
        // Сохранение не должно выбрасывать исключение
        assertDoesNotThrow(() -> walletService.saveWallet(username));
    }

    @Test
    void testSaveWalletNotFound() {
        // Сохранение несуществующего кошелька не должно выбрасывать исключение
        assertDoesNotThrow(() -> walletService.saveWallet("nonexistent"));
    }

    @Test
    void testWalletIsolationBetweenUsers() {
        String user1 = "user1";
        String user2 = "user2";
        
        Wallet wallet1 = walletService.getOrCreateWallet(user1);
        Wallet wallet2 = walletService.getOrCreateWallet(user2);
        
        wallet1.addTransaction(new Transaction("Еда", 500, Transaction.TransactionType.EXPENSE, user1));
        wallet2.addTransaction(new Transaction("Транспорт", 1000, Transaction.TransactionType.EXPENSE, user2));
        
        assertEquals(1, wallet1.getTransactions().size());
        assertEquals(1, wallet2.getTransactions().size());
        assertNotEquals(wallet1, wallet2);
    }
}

