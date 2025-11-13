package org.example.service;

import org.example.model.Transaction;
import org.example.model.Wallet;
import org.example.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {
    private WalletRepository walletRepository;
    private TransactionService transactionService;
    private String username;

    @BeforeEach
    void setUp() {
        walletRepository = new WalletRepository();
        transactionService = new TransactionService(walletRepository);
        username = "testuser";
    }

    @Test
    void testAddIncome() {
        Transaction transaction = transactionService.addIncome(username, "Зарплата", 50000);
        
        assertNotNull(transaction);
        assertEquals(Transaction.TransactionType.INCOME, transaction.getType());
        assertEquals("Зарплата", transaction.getCategory());
        assertEquals(50000, transaction.getAmount());
        assertEquals(username, transaction.getUsername());
        
        Wallet wallet = walletRepository.getOrCreate(username);
        assertTrue(wallet.getTransactions().contains(transaction));
        assertTrue(wallet.findCategory("Зарплата").isPresent());
    }

    @Test
    void testAddExpense() {
        Transaction transaction = transactionService.addExpense(username, "Еда", 500);
        
        assertNotNull(transaction);
        assertEquals(Transaction.TransactionType.EXPENSE, transaction.getType());
        assertEquals("Еда", transaction.getCategory());
        assertEquals(500, transaction.getAmount());
        
        Wallet wallet = walletRepository.getOrCreate(username);
        assertTrue(wallet.getTransactions().contains(transaction));
        assertTrue(wallet.findCategory("Еда").isPresent());
    }

    @Test
    void testAddIncomeInvalidCategory() {
        assertThrows(IllegalArgumentException.class, () -> 
            transactionService.addIncome(username, "", 1000));
    }

    @Test
    void testAddIncomeInvalidAmount() {
        assertThrows(IllegalArgumentException.class, () -> 
            transactionService.addIncome(username, "Зарплата", 0));
        assertThrows(IllegalArgumentException.class, () -> 
            transactionService.addIncome(username, "Зарплата", -100));
    }

    @Test
    void testGetTotalIncome() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addIncome(username, "Бонус", 10000);
        transactionService.addExpense(username, "Еда", 500);
        
        assertEquals(60000, transactionService.getTotalIncome(username));
    }

    @Test
    void testGetTotalExpense() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Транспорт", 1000);
        
        assertEquals(1500, transactionService.getTotalExpense(username));
    }

    @Test
    void testGetIncomeByCategory() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addIncome(username, "Зарплата", 30000);
        transactionService.addIncome(username, "Бонус", 10000);
        
        assertEquals(80000, transactionService.getIncomeByCategory(username, "Зарплата"));
        assertEquals(10000, transactionService.getIncomeByCategory(username, "Бонус"));
        assertEquals(0, transactionService.getIncomeByCategory(username, "Несуществующая"));
    }

    @Test
    void testGetExpenseByCategory() {
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Еда", 300);
        transactionService.addExpense(username, "Транспорт", 1000);
        
        assertEquals(800, transactionService.getExpenseByCategory(username, "Еда"));
        assertEquals(1000, transactionService.getExpenseByCategory(username, "Транспорт"));
        assertEquals(0, transactionService.getExpenseByCategory(username, "Несуществующая"));
    }

    @Test
    void testGetExpenseByCategories() {
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Транспорт", 1000);
        transactionService.addExpense(username, "Развлечения", 2000);
        
        List<String> categories = List.of("Еда", "Транспорт");
        assertEquals(1500, transactionService.getExpenseByCategories(username, categories));
    }

    @Test
    void testGetIncomeByCategories() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addIncome(username, "Бонус", 10000);
        transactionService.addIncome(username, "Подарок", 5000);
        
        List<String> categories = List.of("Зарплата", "Бонус");
        assertEquals(60000, transactionService.getIncomeByCategories(username, categories));
    }

    @Test
    void testGetIncomes() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addIncome(username, "Бонус", 10000);
        transactionService.addExpense(username, "Еда", 500);
        
        List<Transaction> incomes = transactionService.getIncomes(username);
        assertEquals(2, incomes.size());
        assertTrue(incomes.stream().allMatch(t -> t.getType() == Transaction.TransactionType.INCOME));
    }

    @Test
    void testGetExpenses() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Транспорт", 1000);
        
        List<Transaction> expenses = transactionService.getExpenses(username);
        assertEquals(2, expenses.size());
        assertTrue(expenses.stream().allMatch(t -> t.getType() == Transaction.TransactionType.EXPENSE));
    }

    @Test
    void testGetIncomesByCategory() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addIncome(username, "Зарплата", 30000);
        transactionService.addIncome(username, "Бонус", 10000);
        
        List<Transaction> incomes = transactionService.getIncomesByCategory(username, "Зарплата");
        assertEquals(2, incomes.size());
        assertTrue(incomes.stream().allMatch(t -> t.getCategory().equals("Зарплата")));
    }

    @Test
    void testGetExpensesByCategory() {
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Еда", 300);
        transactionService.addExpense(username, "Транспорт", 1000);
        
        List<Transaction> expenses = transactionService.getExpensesByCategory(username, "Еда");
        assertEquals(2, expenses.size());
        assertTrue(expenses.stream().allMatch(t -> t.getCategory().equals("Еда")));
    }
}

