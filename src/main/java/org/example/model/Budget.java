package org.example.model;

import java.util.Objects;

/**
 * Модель бюджета для категории расходов.
 * Хранит информацию о лимите бюджета и категории.
 */
public class Budget {
    private final String category;
    private final String username;
    private int limit;

    /**
     * Создает новый бюджет для категории.
     * 
     * @param category название категории
     * @param limit лимит бюджета
     * @param username имя пользователя-владельца
     */
    public Budget(String category, int limit, String username) {
        this.category = category;
        this.limit = limit;
        this.username = username;
    }

    public String getCategory() {
        return category;
    }

    public int getLimit() {
        return limit;
    }

    /**
     * Устанавливает новый лимит бюджета.
     * 
     * @param limit новый лимит
     */
    public void setLimit(int limit) {
        this.limit = limit;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Budget budget = (Budget) o;
        return Objects.equals(category, budget.category) && Objects.equals(username, budget.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, username);
    }
}

