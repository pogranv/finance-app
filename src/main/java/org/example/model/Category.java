package org.example.model;

import java.util.Objects;

/**
 * Модель категории для доходов и расходов.
 */
public class Category {
    private final String name;
    private final String username;

    /**
     * Создает новую категорию.
     * 
     * @param name название категории
     * @param username имя пользователя-владельца
     */
    public Category(String name, String username) {
        this.name = name;
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return Objects.equals(name, category.name) && Objects.equals(username, category.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, username);
    }
}

