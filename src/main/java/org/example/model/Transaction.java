package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Модель транзакции (доход или расход).
 * Содержит информацию о сумме, категории, типе и времени операции.
 */
public class Transaction {
    private String id;
    private String category;
    private int amount;
    private TransactionType type;
    private LocalDateTime timestamp;
    private String username;

    /**
     * Тип транзакции.
     */
    public enum TransactionType {
        INCOME,  // Доход
        EXPENSE  // Расход
    }

    /**
     * Создает новую транзакцию.
     * 
     * @param category категория транзакции
     * @param amount сумма транзакции
     * @param type тип транзакции (доход или расход)
     * @param username имя пользователя
     */
    public Transaction(String category, int amount, TransactionType type, String username) {
        this.id = UUID.randomUUID().toString();
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.username = username;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Создает транзакцию с указанным временем (для загрузки из файла).
     */
    public Transaction(String id, String category, int amount, TransactionType type, 
                       String username, LocalDateTime timestamp) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.username = username;
        this.timestamp = timestamp;
    }

    /**
     * Конструктор без параметров для Gson (используется только для десериализации).
     */
    @SuppressWarnings("unused")
    private Transaction() {
        // Используется только Gson для десериализации
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public int getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return String.format("%s: %d (%s) - %s", category, amount, type, timestamp);
    }
}

