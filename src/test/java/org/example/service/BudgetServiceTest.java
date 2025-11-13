package org.example.service;

import org.example.model.Budget;
import org.example.model.Wallet;
import org.example.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BudgetServiceTest {
    private WalletRepository walletRepository;
    private BudgetService budgetService;
    private TransactionService transactionService;
    private String username;

    @BeforeEach
    void setUp() {
        walletRepository = new WalletRepository();
        budgetService = new BudgetService(walletRepository);
        transactionService = new TransactionService(walletRepository);
        username = "testuser";
        
        // Создаем категорию через транзакцию
        transactionService.addExpense(username, "Еда", 100);
    }

    @Test
    void testSetBudget() {
        Budget budget = budgetService.setBudget(username, "Еда", 4000);
        
        assertNotNull(budget);
        assertEquals("Еда", budget.getCategory());
        assertEquals(4000, budget.getLimit());
        assertEquals(username, budget.getUsername());
        
        Optional<Budget> found = budgetService.getBudget(username, "Еда");
        assertTrue(found.isPresent());
        assertEquals(4000, found.get().getLimit());
    }

    @Test
    void testSetBudgetInvalidCategory() {
        assertThrows(IllegalArgumentException.class, () -> 
            budgetService.setBudget(username, "", 4000));
    }

    @Test
    void testSetBudgetInvalidLimit() {
        assertThrows(IllegalArgumentException.class, () -> 
            budgetService.setBudget(username, "Еда", 0));
        assertThrows(IllegalArgumentException.class, () -> 
            budgetService.setBudget(username, "Еда", -100));
    }

    @Test
    void testSetBudgetForNonExistentCategory() {
        assertThrows(IllegalArgumentException.class, () -> 
            budgetService.setBudget(username, "Несуществующая", 4000));
    }

    @Test
    void testSetBudgetForIncomeCategory() {
        transactionService.addIncome(username, "Зарплата", 50000);
        assertThrows(IllegalArgumentException.class, () -> 
            budgetService.setBudget(username, "Зарплата", 4000));
    }

    @Test
    void testUpdateBudget() {
        budgetService.setBudget(username, "Еда", 4000);
        boolean updated = budgetService.updateBudget(username, "Еда", 5000);
        
        assertTrue(updated);
        Optional<Budget> budget = budgetService.getBudget(username, "Еда");
        assertTrue(budget.isPresent());
        assertEquals(5000, budget.get().getLimit());
    }

    @Test
    void testUpdateBudgetNotFound() {
        assertThrows(IllegalArgumentException.class, () -> 
            budgetService.updateBudget(username, "Несуществующая", 5000));
    }

    @Test
    void testRemoveBudget() {
        budgetService.setBudget(username, "Еда", 4000);
        boolean removed = budgetService.removeBudget(username, "Еда");
        
        assertTrue(removed);
        Optional<Budget> budget = budgetService.getBudget(username, "Еда");
        assertFalse(budget.isPresent());
    }

    @Test
    void testRemoveBudgetNotFound() {
        boolean removed = budgetService.removeBudget(username, "Несуществующая");
        assertFalse(removed);
    }

    @Test
    void testGetAllBudgets() {
        transactionService.addExpense(username, "Транспорт", 100);
        transactionService.addExpense(username, "Развлечения", 100);
        
        budgetService.setBudget(username, "Еда", 4000);
        budgetService.setBudget(username, "Транспорт", 2000);
        budgetService.setBudget(username, "Развлечения", 3000);
        
        List<Budget> budgets = budgetService.getAllBudgets(username);
        assertEquals(3, budgets.size());
    }

    @Test
    void testGetRemainingBudget() {
        budgetService.setBudget(username, "Еда", 4000);
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Еда", 300);
        
        int totalExpense = transactionService.getExpenseByCategory(username, "Еда");
        // Учитываем начальную транзакцию 100 из setUp, итого: 100 + 500 + 300 = 900
        Integer remaining = budgetService.getRemainingBudget(username, "Еда", totalExpense);
        
        assertNotNull(remaining);
        assertEquals(3100, remaining); // 4000 - 900 = 3100
    }

    @Test
    void testGetRemainingBudgetExceeded() {
        budgetService.setBudget(username, "Еда", 4000);
        transactionService.addExpense(username, "Еда", 5000);
        
        int totalExpense = transactionService.getExpenseByCategory(username, "Еда");
        // Учитываем начальную транзакцию 100 из setUp, итого: 100 + 5000 = 5100
        Integer remaining = budgetService.getRemainingBudget(username, "Еда", totalExpense);
        
        assertNotNull(remaining);
        assertEquals(-1100, remaining); // 4000 - 5100 = -1100
    }

    @Test
    void testGetRemainingBudgetNotSet() {
        int totalExpense = transactionService.getExpenseByCategory(username, "Еда");
        Integer remaining = budgetService.getRemainingBudget(username, "Еда", totalExpense);
        
        assertNull(remaining);
    }

    @Test
    void testSetBudgetUpdatesExisting() {
        budgetService.setBudget(username, "Еда", 4000);
        
        budgetService.setBudget(username, "Еда", 5000);
        Budget budget2 = budgetService.getBudget(username, "Еда").get();
        
        assertEquals(5000, budget2.getLimit());
        // Проверяем, что это тот же объект (обновлен, а не создан новый)
        Wallet wallet = walletRepository.getOrCreate(username);
        assertEquals(1, wallet.getBudgets().size());
    }
}

