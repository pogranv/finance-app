package org.example.service;

import org.example.model.*;
import org.example.repository.WalletRepository;
import org.example.util.Validator;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для управления транзакциями (доходами и расходами).
 */
public class TransactionService {
    private final WalletRepository walletRepository;

    /**
     * Создает новый сервис для управления транзакциями.
     * 
     * @param walletRepository репозиторий для хранения кошельков
     */
    public TransactionService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    /**
     * Добавляет доход в кошелек пользователя.
     * 
     * @param username имя пользователя
     * @param category категория дохода
     * @param amount сумма дохода
     * @return созданная транзакция
     * @throws IllegalArgumentException если данные невалидны
     */
    public Transaction addIncome(String username, String category, int amount) throws IllegalArgumentException {
        validateTransaction(category, amount);
        
        Wallet wallet = walletRepository.getOrCreate(username);
        
        // Добавляем категорию, если её нет
        if (wallet.findCategory(category).isEmpty()) {
            wallet.addCategory(new Category(category, username));
        }
        
        Transaction transaction = new Transaction(category, amount, Transaction.TransactionType.INCOME, username);
        wallet.addTransaction(transaction);
        
        return transaction;
    }

    /**
     * Добавляет расход в кошелек пользователя.
     * 
     * @param username имя пользователя
     * @param category категория расхода
     * @param amount сумма расхода
     * @return созданная транзакция
     * @throws IllegalArgumentException если данные невалидны
     */
    public Transaction addExpense(String username, String category, int amount) throws IllegalArgumentException {
        validateTransaction(category, amount);
        
        Wallet wallet = walletRepository.getOrCreate(username);
        
        // Добавляем категорию, если её нет
        if (wallet.findCategory(category).isEmpty()) {
            wallet.addCategory(new Category(category, username));
        }
        
        Transaction transaction = new Transaction(category, amount, Transaction.TransactionType.EXPENSE, username);
        wallet.addTransaction(transaction);
        
        return transaction;
    }

    /**
     * Вычисляет общую сумму доходов пользователя.
     * 
     * @param username имя пользователя
     * @return общая сумма доходов
     */
    public int getTotalIncome(String username) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.INCOME)
                .mapToInt(Transaction::getAmount)
                .sum();
    }

    /**
     * Вычисляет общую сумму расходов пользователя.
     * 
     * @param username имя пользователя
     * @return общая сумма расходов
     */
    public int getTotalExpense(String username) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                .mapToInt(Transaction::getAmount)
                .sum();
    }

    /**
     * Вычисляет сумму доходов по категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @return сумма доходов по категории
     */
    public int getIncomeByCategory(String username, String category) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.INCOME && t.getCategory().equals(category))
                .mapToInt(Transaction::getAmount)
                .sum();
    }

    /**
     * Вычисляет сумму расходов по категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @return сумма расходов по категории
     */
    public int getExpenseByCategory(String username, String category) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE && t.getCategory().equals(category))
                .mapToInt(Transaction::getAmount)
                .sum();
    }

    /**
     * Вычисляет сумму расходов по нескольким категориям.
     * 
     * @param username имя пользователя
     * @param categories список категорий
     * @return сумма расходов по категориям
     */
    public int getExpenseByCategories(String username, List<String> categories) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE 
                        && categories.contains(t.getCategory()))
                .mapToInt(Transaction::getAmount)
                .sum();
    }

    /**
     * Вычисляет сумму доходов по нескольким категориям.
     * 
     * @param username имя пользователя
     * @param categories список категорий
     * @return сумма доходов по категориям
     */
    public int getIncomeByCategories(String username, List<String> categories) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.INCOME 
                        && categories.contains(t.getCategory()))
                .mapToInt(Transaction::getAmount)
                .sum();
    }

    /**
     * Получает все доходы пользователя.
     * 
     * @param username имя пользователя
     * @return список доходов
     */
    public List<Transaction> getIncomes(String username) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.INCOME)
                .collect(Collectors.toList());
    }

    /**
     * Получает все расходы пользователя.
     * 
     * @param username имя пользователя
     * @return список расходов
     */
    public List<Transaction> getExpenses(String username) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                .collect(Collectors.toList());
    }

    /**
     * Получает все доходы по категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @return список доходов
     */
    public List<Transaction> getIncomesByCategory(String username, String category) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.INCOME && t.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    /**
     * Получает все расходы по категории.
     * 
     * @param username имя пользователя
     * @param category категория
     * @return список расходов
     */
    public List<Transaction> getExpensesByCategory(String username, String category) {
        Wallet wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE && t.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    private void validateTransaction(String category, int amount) {
        if (!Validator.isValidCategory(category)) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше 0");
        }
    }
}

