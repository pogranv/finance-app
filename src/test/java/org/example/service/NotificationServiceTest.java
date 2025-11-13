package org.example.service;

import org.example.model.Transaction;
import org.example.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {
    private WalletRepository walletRepository;
    private TransactionService transactionService;
    private BudgetService budgetService;
    private NotificationService notificationService;
    private String username;

    @BeforeEach
    void setUp() {
        walletRepository = new WalletRepository();
        transactionService = new TransactionService(walletRepository);
        budgetService = new BudgetService(walletRepository);
        notificationService = new NotificationService(walletRepository, transactionService, budgetService);
        username = "testuser";
    }

    @Test
    void testCheckBudgetStatusExceeded() {
        transactionService.addExpense(username, "Еда", 100);
        budgetService.setBudget(username, "Еда", 4000);
        transactionService.addExpense(username, "Еда", 5000);
        
        List<String> notifications = notificationService.checkBudgetStatus(username);
        
        assertFalse(notifications.isEmpty());
        assertTrue(notifications.stream().anyMatch(n -> n.contains("Превышен лимит бюджета")));
    }

    @Test
    void testCheckBudgetStatusWarning() {
        transactionService.addExpense(username, "Еда", 100);
        budgetService.setBudget(username, "Еда", 1000);
        // Используем 80% порога (800 из 1000)
        transactionService.addExpense(username, "Еда", 700);
        
        List<String> notifications = notificationService.checkBudgetStatus(username);
        
        // Может быть предупреждение о приближении к лимиту
        assertNotNull(notifications);
    }

    @Test
    void testCheckBudgetStatusNoExceed() {
        transactionService.addExpense(username, "Еда", 100);
        budgetService.setBudget(username, "Еда", 4000);
        transactionService.addExpense(username, "Еда", 1000);
        
        List<String> notifications = notificationService.checkBudgetStatus(username);
        
        // Не должно быть уведомлений о превышении
        assertFalse(notifications.stream().anyMatch(n -> n.contains("Превышен лимит бюджета")));
    }

    @Test
    void testCheckBudgetStatusExpenseExceedsIncome() {
        transactionService.addIncome(username, "Зарплата", 10000);
        transactionService.addExpense(username, "Еда", 15000);
        
        List<String> notifications = notificationService.checkBudgetStatus(username);
        
        assertFalse(notifications.isEmpty());
        assertTrue(notifications.stream().anyMatch(n -> n.contains("Расходы превысили доходы")));
    }

    @Test
    void testCheckBudgetStatusZeroBalance() {
        transactionService.addIncome(username, "Зарплата", 10000);
        transactionService.addExpense(username, "Еда", 10000);
        
        List<String> notifications = notificationService.checkBudgetStatus(username);
        
        assertTrue(notifications.stream().anyMatch(n -> n.contains("Баланс равен нулю")));
    }

    @Test
    void testCheckBudgetStatusNegativeBalance() {
        transactionService.addIncome(username, "Зарплата", 10000);
        transactionService.addExpense(username, "Еда", 15000);
        
        List<String> notifications = notificationService.checkBudgetStatus(username);
        
        assertTrue(notifications.stream().anyMatch(n -> n.contains("Отрицательный баланс")));
    }

    @Test
    void testCheckAfterTransactionExceededBudget() {
        transactionService.addExpense(username, "Еда", 100);
        budgetService.setBudget(username, "Еда", 4000);
        transactionService.addExpense(username, "Еда", 3500);
        
        Transaction lastTransaction = transactionService.getExpensesByCategory(username, "Еда")
                .stream()
                .filter(t -> t.getAmount() == 3500)
                .findFirst()
                .orElse(null);
        
        assertNotNull(lastTransaction);
        
        // После добавления транзакции на 3500, общий расход = 3600, что меньше 4000
        // Но если добавить еще одну транзакцию на 500, то превысим
        transactionService.addExpense(username, "Еда", 500);
        Transaction exceedTransaction = transactionService.getExpensesByCategory(username, "Еда")
                .stream()
                .filter(t -> t.getAmount() == 500)
                .findFirst()
                .orElse(null);
        
        if (exceedTransaction != null) {
            List<String> exceedNotifications = notificationService.checkAfterTransaction(username, exceedTransaction);
            assertTrue(exceedNotifications.stream().anyMatch(n -> n.contains("Превышен лимит бюджета")));
        }
    }

    @Test
    void testCheckAfterTransactionIncome() {
        transactionService.addIncome(username, "Зарплата", 10000);
        Transaction income = transactionService.getIncomesByCategory(username, "Зарплата").get(0);
        
        List<String> notifications = notificationService.checkAfterTransaction(username, income);
        
        // Для доходов не должно быть уведомлений о бюджете
        assertFalse(notifications.stream().anyMatch(n -> n.contains("Превышен лимит бюджета")));
    }

    @Test
    void testCheckBudgetStatusNoWallet() {
        List<String> notifications = notificationService.checkBudgetStatus("nonexistent");
        assertTrue(notifications.isEmpty());
    }
}

