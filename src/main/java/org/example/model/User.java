package org.example.model;

import java.util.Objects;

/**
 * Модель пользователя системы.
 * Хранит информацию о логине и пароле для авторизации.
 */
public class User {
    private final String username;
    private String password;

    /**
     * Создает нового пользователя.
     * 
     * @param username логин пользователя
     * @param password пароль пользователя
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * Возвращает логин пользователя.
     * 
     * @return логин
     */
    public String getUsername() {
        return username;
    }

    /**
     * Возвращает пароль пользователя.
     * 
     * @return пароль
     */
    public String getPassword() {
        return password;
    }

    /**
     * Устанавливает новый пароль.
     * 
     * @param password новый пароль
     */
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }
}

