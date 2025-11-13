package org.example.service;

import org.example.model.Budget;
import org.example.model.Transaction;
import org.example.model.Wallet;
import org.example.repository.WalletRepository;
import org.example.util.Validator;

import java.util.List;
import java.util.Optional;

/**
 * Сервис для управления бюджетами по категориям.
 */
public class BudgetService {
    private final WalletRepository walletRepository;

    /**
     * Создает новый сервис для управления бюджетами.
     * 
     * @param walletRepository репозиторий для хранения кошельков
     */
    public BudgetService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    /**
     * Устанавливает бюджет для категории расходов.
     * 
     * @param username имя пользователя
     * @param category категория
     * @param limit лимит бюджета
     * @return созданный или обновленный бюджет
     * @throws IllegalArgumentException если данные невалидны
     */
    public Budget setBudget(String username, String category, int limit) throws IllegalArgumentException {
        if (!Validator.isValidCategory(category)) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
        if (limit <= 0) {
            throw new IllegalArgumentException("Лимит бюджета должен быть больше 0");
        }

        Wallet wallet = walletRepository.getOrCreate(username);
        
        // Проверяем, существует ли категория
        if (wallet.findCategory(category).isEmpty()) {
            throw new IllegalArgumentException("Категория '" + category + "' не существует. Сначала добавьте транзакцию с этой категорией.");
        }
        
        // Проверяем, что категория используется в расходах (бюджеты только для расходов)
        boolean hasExpenses = wallet.getTransactions().stream()
                .anyMatch(t -> t.getType() == Transaction.TransactionType.EXPENSE && t.getCategory().equals(category));
        
        if (!hasExpenses) {
            throw new IllegalArgumentException("Бюджет можно устанавливать только для категорий расходов. Категория '" + category + "' не используется в расходах.");
        }
        
        Budget budget = new Budget(category, limit, username);
        wallet.addOrUpdateBudget(budget);
        
        return budget;
    }

    /**
     * Обновляет бюджет для категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @param newLimit новый лимит бюджета
     * @return true, если бюджет обновлен
     * @throws IllegalArgumentException если данные невалидны
     */
    public boolean updateBudget(String username, String category, int newLimit) throws IllegalArgumentException {
        if (!Validator.isValidCategory(category)) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
        if (newLimit <= 0) {
            throw new IllegalArgumentException("Лимит бюджета должен быть больше 0");
        }

        Wallet wallet = walletRepository.getOrCreate(username);
        Optional<Budget> budgetOpt = wallet.findBudget(category);
        
        if (budgetOpt.isEmpty()) {
            throw new IllegalArgumentException("Бюджет для категории '" + category + "' не найден");
        }

        Budget budget = budgetOpt.get();
        budget.setLimit(newLimit);
        return true;
    }

    /**
     * Удаляет бюджет для категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @return true, если бюджет удален
     */
    public boolean removeBudget(String username, String category) {
        Wallet wallet = walletRepository.getOrCreate(username);
        Optional<Budget> budgetOpt = wallet.findBudget(category);
        
        if (budgetOpt.isEmpty()) {
            return false;
        }

        wallet.removeBudget(category);
        return true;
    }

    /**
     * Получает бюджет для категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @return Optional с бюджетом, если найден
     */
    public Optional<Budget> getBudget(String username, String category) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.findBudget(category);
    }

    /**
     * Получает все бюджеты пользователя.
     * 
     * @param username имя пользователя
     * @return список бюджетов
     */
    public List<Budget> getAllBudgets(String username) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getBudgets();
    }

    /**
     * Вычисляет оставшийся бюджет для категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @param totalExpense общая сумма расходов по категории
     * @return оставшийся бюджет (может быть отрицательным)
     */
    public Integer getRemainingBudget(String username, String category, int totalExpense) {
        Optional<Budget> budgetOpt = getBudget(username, category);
        if (budgetOpt.isEmpty()) {
            return null; // Бюджет не установлен
        }
        Budget budget = budgetOpt.get();
        return budget.getLimit() - totalExpense;
    }
}

