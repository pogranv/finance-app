package org.example.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Модель кошелька пользователя.
 * Хранит все транзакции, категории и бюджеты пользователя.
 */
public class Wallet {
    private final String username;
    private final List<Transaction> transactions;
    private final List<Category> categories;
    private final List<Budget> budgets;

    /**
     * Создает новый кошелек для пользователя.
     * 
     * @param username имя пользователя
     */
    public Wallet(String username) {
        this.username = username;
        this.transactions = new ArrayList<>();
        this.categories = new ArrayList<>();
        this.budgets = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public List<Category> getCategories() {
        return new ArrayList<>(categories);
    }

    public List<Budget> getBudgets() {
        return new ArrayList<>(budgets);
    }

    /**
     * Добавляет транзакцию в кошелек.
     * 
     * @param transaction транзакция для добавления
     */
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    /**
     * Добавляет категорию в кошелек.
     * 
     * @param category категория для добавления
     */
    public void addCategory(Category category) {
        if (!categories.contains(category)) {
            categories.add(category);
        }
    }

    /**
     * Добавляет или обновляет бюджет для категории.
     * 
     * @param budget бюджет для добавления/обновления
     */
    public void addOrUpdateBudget(Budget budget) {
        budgets.removeIf(b -> b.getCategory().equals(budget.getCategory()));
        budgets.add(budget);
    }

    /**
     * Удаляет транзакцию из кошелька.
     * 
     * @param transaction транзакция для удаления
     */
    public void removeTransaction(Transaction transaction) {
        transactions.remove(transaction);
    }

    /**
     * Удаляет категорию из кошелька.
     * Также удаляет связанный бюджет для этой категории.
     * 
     * @param category категория для удаления
     */
    public void removeCategory(Category category) {
        categories.remove(category);
        removeBudget(category.getName());
    }

    /**
     * Удаляет бюджет для категории.
     * 
     * @param category название категории
     */
    public void removeBudget(String category) {
        budgets.removeIf(b -> b.getCategory().equals(category));
    }

    /**
     * Находит бюджет для категории.
     * 
     * @param category название категории
     * @return Optional с бюджетом, если найден
     */
    public Optional<Budget> findBudget(String category) {
        return budgets.stream()
                .filter(b -> b.getCategory().equals(category))
                .findFirst();
    }

    /**
     * Находит категорию по имени.
     * 
     * @param name название категории
     * @return Optional с категорией, если найдена
     */
    public Optional<Category> findCategory(String name) {
        return categories.stream()
                .filter(c -> c.getName().equals(name))
                .findFirst();
    }

    /**
     * Очищает все транзакции из кошелька.
     */
    public void clearTransactions() {
        transactions.clear();
    }

    /**
     * Очищает все категории из кошелька.
     */
    public void clearCategories() {
        categories.clear();
    }

    /**
     * Очищает все бюджеты из кошелька.
     */
    public void clearBudgets() {
        budgets.clear();
    }
}

