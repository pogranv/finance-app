package org.example.util;

import java.util.Optional;

/**
 * Утилита для валидации пользовательского ввода.
 */
public class Validator {
    /**
     * Проверяет, является ли строка валидным логином.
     * 
     * @param username логин для проверки
     * @return true, если логин валиден
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        // Логин должен содержать только буквы, цифры и подчеркивания, длина от 3 до 20
        return username.matches("^[a-zA-Z0-9_]{3,20}$");
    }

    /**
     * Проверяет, является ли строка валидным паролем.
     * 
     * @param password пароль для проверки
     * @return true, если пароль валиден
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        // Пароль должен быть не менее 3 символов
        return password.length() >= 3;
    }

    /**
     * Проверяет, является ли строка валидной суммой.
     * 
     * @param amount строка с суммой
     * @return true, если сумма валидна
     */
    public static boolean isValidAmount(String amount) {
        if (amount == null || amount.trim().isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(amount);
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Парсит сумму из строки.
     * 
     * @param amount строка с суммой
     * @return Optional с суммой, если валидна
     */
    public static Optional<Integer> parseAmount(String amount) {
        if (amount == null || amount.trim().isEmpty()) {
            return Optional.empty();
        }
        try {
            int value = Integer.parseInt(amount);
            return value > 0 ? Optional.of(value) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * Проверяет, является ли строка валидным названием категории.
     * 
     * @param category название категории
     * @return true, если категория валидна
     */
    public static boolean isValidCategory(String category) {
        return category != null && !category.trim().isEmpty();
    }
}

