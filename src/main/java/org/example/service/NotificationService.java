package org.example.service;

import org.example.config.AppConfig;
import org.example.model.Budget;
import org.example.model.Transaction;
import org.example.repository.WalletRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для оповещений пользователя о превышении лимитов и других важных событиях.
 */
public class NotificationService {
    private final WalletRepository walletRepository;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final AppConfig config;

    /**
     * Создает новый сервис для оповещений.
     * 
     * @param walletRepository репозиторий для хранения кошельков
     * @param transactionService сервис для работы с транзакциями
     * @param budgetService сервис для работы с бюджетами
     */
    public NotificationService(WalletRepository walletRepository, 
                               TransactionService transactionService,
                               BudgetService budgetService) {
        this.walletRepository = walletRepository;
        this.transactionService = transactionService;
        this.budgetService = budgetService;
        this.config = AppConfig.getInstance();
    }

    /**
     * Проверяет состояние бюджета и возвращает список оповещений.
     * 
     * @param username имя пользователя
     * @return список оповещений
     */
    public List<String> checkBudgetStatus(String username) {
        List<String> notifications = new ArrayList<>();
        
        var walletOpt = walletRepository.findByUsername(username);
        if (walletOpt.isEmpty()) {
            return notifications;
        }

        var wallet = walletOpt.get();
        int totalIncome = transactionService.getTotalIncome(username);
        int totalExpense = transactionService.getTotalExpense(username);

        // Проверка превышения расходов над доходами
        if (totalExpense > totalIncome) {
            notifications.add("ВНИМАНИЕ: Расходы превысили доходы! Перерасход: " + 
                    (totalExpense - totalIncome));
        }

        // Проверка нулевого баланса
        int balance = totalIncome - totalExpense;
        if (balance == 0) {
            notifications.add("Внимание: Баланс равен нулю.");
        } else if (balance < 0) {
            notifications.add("КРИТИЧНО: Отрицательный баланс! Долг: " + Math.abs(balance));
        }

        // Проверка бюджетов по категориям
        for (Budget budget : wallet.getBudgets()) {
            String category = budget.getCategory();
            int expense = transactionService.getExpenseByCategory(username, category);
            int limit = budget.getLimit();
            int remaining = limit - expense;
            double usagePercent = (double) expense / limit;

            // Превышение лимита
            if (expense > limit) {
                notifications.add("Превышен лимит бюджета для категории '" + category + 
                        "'. Превышение: " + Math.abs(remaining));
            }
            // Предупреждение при достижении порога (например, 80%)
            else if (usagePercent >= config.getWarningThreshold() && usagePercent < 1.0) {
                notifications.add("Бюджет категории '" + category + "' почти исчерпан (" + 
                        String.format("%.0f", usagePercent * 100) + "%). Осталось: " + remaining);
            }
        }

        return notifications;
    }

    /**
     * Проверяет состояние бюджета после добавления транзакции.
     * 
     * @param username имя пользователя
     * @param transaction добавленная транзакция
     * @return список оповещений
     */
    public List<String> checkAfterTransaction(String username, Transaction transaction) {
        List<String> notifications = new ArrayList<>();

        // Если это расход, проверяем бюджет
        if (transaction.getType() == Transaction.TransactionType.EXPENSE) {
            var budgetOpt = budgetService.getBudget(username, transaction.getCategory());
            if (budgetOpt.isPresent()) {
                Budget budget = budgetOpt.get();
                int expense = transactionService.getExpenseByCategory(username, transaction.getCategory());
                int limit = budget.getLimit();
                int remaining = limit - expense;

                if (expense > limit) {
                    notifications.add("Превышен лимит бюджета для категории '" + transaction.getCategory() + 
                            "'. Превышение: " + Math.abs(remaining));
                } else {
                    double usagePercent = (double) expense / limit;
                    if (usagePercent >= config.getWarningThreshold()) {
                        notifications.add("Бюджет категории '" + transaction.getCategory() + 
                                "' почти исчерпан (" + String.format("%.0f", usagePercent * 100) + 
                                "%). Осталось: " + remaining);
                    }
                }
            }
        }

        // Проверка общего баланса
        int totalIncome = transactionService.getTotalIncome(username);
        int totalExpense = transactionService.getTotalExpense(username);
        if (totalExpense > totalIncome) {
            notifications.add("ВНИМАНИЕ: Расходы превысили доходы! Перерасход: " + 
                    (totalExpense - totalIncome));
        }

        return notifications;
    }
}

