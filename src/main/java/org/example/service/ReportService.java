package org.example.service;

import org.example.model.Budget;
import org.example.model.Transaction;
import org.example.model.Wallet;
import org.example.repository.WalletRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для генерации отчетов и статистики.
 */
public class ReportService {
    private final WalletRepository walletRepository;
    private final TransactionService transactionService;
    private final BudgetService budgetService;

    /**
     * Создает новый сервис для генерации отчетов.
     * 
     * @param walletRepository репозиторий для хранения кошельков
     * @param transactionService сервис для работы с транзакциями
     * @param budgetService сервис для работы с бюджетами
     */
    public ReportService(WalletRepository walletRepository,
                        TransactionService transactionService,
                        BudgetService budgetService) {
        this.walletRepository = walletRepository;
        this.transactionService = transactionService;
        this.budgetService = budgetService;
    }

    /**
     * Генерирует полный отчет о финансах пользователя.
     * 
     * @param username имя пользователя
     * @return текст отчета
     */
    public String generateFullReport(String username) {
        StringBuilder report = new StringBuilder();
        Wallet wallet = walletRepository.getOrCreate(username);

        int totalIncome = transactionService.getTotalIncome(username);
        int totalExpense = transactionService.getTotalExpense(username);
        int balance = totalIncome - totalExpense;

        report.append("═══════════════════════════════════════════════════════════\n");
        report.append("                    ФИНАНСОВЫЙ ОТЧЕТ\n");
        report.append("═══════════════════════════════════════════════════════════\n\n");

        // Общие суммы
        report.append("Общий доход: ").append(totalIncome).append("\n");
        report.append("Общие расходы: ").append(totalExpense).append("\n");
        report.append("Баланс: ").append(balance).append("\n\n");

        // Доходы по категориям
        Map<String, Integer> incomeByCategory = getIncomeByCategoryMap(username);
        if (!incomeByCategory.isEmpty()) {
            report.append("Доходы по категориям:\n");
            for (Map.Entry<String, Integer> entry : incomeByCategory.entrySet()) {
                report.append("  ").append(entry.getKey()).append(": ")
                        .append(entry.getValue()).append("\n");
            }
            report.append("\n");
        }

        // Расходы по категориям
        Map<String, Integer> expenseByCategory = getExpenseByCategoryMap(username);
        if (!expenseByCategory.isEmpty()) {
            report.append("Расходы по категориям:\n");
            for (Map.Entry<String, Integer> entry : expenseByCategory.entrySet()) {
                report.append("  ").append(entry.getKey()).append(": ")
                        .append(entry.getValue()).append("\n");
            }
            report.append("\n");
        }

        // Бюджеты
        List<Budget> budgets = budgetService.getAllBudgets(username);
        if (!budgets.isEmpty()) {
            report.append("Бюджет по категориям:\n");
            for (Budget budget : budgets) {
                String category = budget.getCategory();
                int limit = budget.getLimit();
                int expense = transactionService.getExpenseByCategory(username, category);
                Integer remaining = budgetService.getRemainingBudget(username, category, expense);

                if (remaining != null) {
                    report.append("  ").append(category).append(": ")
                            .append(limit)
                            .append(", Оставшийся бюджет: ")
                            .append(remaining).append("\n");
                }
            }
            report.append("\n");
        }

        report.append("═══════════════════════════════════════════════════════════\n");

        return report.toString();
    }

    /**
     * Генерирует отчет по выбранным категориям.
     * 
     * @param username имя пользователя
     * @param categories список категорий
     * @return текст отчета
     */
    public String generateReportByCategories(String username, List<String> categories) {
        StringBuilder report = new StringBuilder();
        Wallet wallet = walletRepository.getOrCreate(username);

        report.append("═══════════════════════════════════════════════════════════\n");
        report.append("          ОТЧЕТ ПО ВЫБРАННЫМ КАТЕГОРИЯМ\n");
        report.append("═══════════════════════════════════════════════════════════\n\n");

        // Проверяем существование категорий
        List<String> missingCategories = new ArrayList<>();
        for (String category : categories) {
            if (wallet.findCategory(category).isEmpty()) {
                missingCategories.add(category);
            }
        }

        if (!missingCategories.isEmpty()) {
            report.append("Категории не найдены: ").append(String.join(", ", missingCategories)).append("\n\n");
        }

        int totalIncome = transactionService.getIncomeByCategories(username, categories);
        int totalExpense = transactionService.getExpenseByCategories(username, categories);

        report.append("Доходы по выбранным категориям: ").append(totalIncome).append("\n");
        report.append("Расходы по выбранным категориям: ").append(totalExpense).append("\n");
        report.append("Баланс: ").append(totalIncome - totalExpense).append("\n\n");

        for (String category : categories) {
            if (missingCategories.contains(category)) {
                continue;
            }
            int income = transactionService.getIncomeByCategory(username, category);
            int expense = transactionService.getExpenseByCategory(username, category);
            
            report.append("Категория: ").append(category).append("\n");
            report.append("  Доходы: ").append(income).append("\n");
            report.append("  Расходы: ").append(expense).append("\n");
            
            var budgetOpt = budgetService.getBudget(username, category);
            if (budgetOpt.isPresent()) {
                Budget budget = budgetOpt.get();
                Integer remaining = budgetService.getRemainingBudget(username, category, expense);
                if (remaining != null) {
                    report.append("  Бюджет: ").append(budget.getLimit())
                            .append(", Осталось: ").append(remaining).append("\n");
                }
            }
            report.append("\n");
        }

        report.append("═══════════════════════════════════════════════════════════\n");

        return report.toString();
    }

    /**
     * Генерирует отчет за период.
     * 
     * @param username имя пользователя
     * @param startDate начало периода
     * @param endDate конец периода
     * @return текст отчета
     */
    public String generateReportByPeriod(String username, LocalDateTime startDate, LocalDateTime endDate) {
        StringBuilder report = new StringBuilder();
        Wallet wallet = walletRepository.getOrCreate(username);

        List<Transaction> transactions = wallet.getTransactions().stream()
                .filter(t -> !t.getTimestamp().isBefore(startDate) && !t.getTimestamp().isAfter(endDate))
                .collect(Collectors.toList());

        int totalIncome = transactions.stream()
                .filter(t -> t.getType() == Transaction.TransactionType.INCOME)
                .mapToInt(Transaction::getAmount)
                .sum();

        int totalExpense = transactions.stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                .mapToInt(Transaction::getAmount)
                .sum();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        report.append("═══════════════════════════════════════════════════════════\n");
        report.append("              ОТЧЕТ ЗА ПЕРИОД\n");
        report.append("═══════════════════════════════════════════════════════════\n\n");
        report.append("Период: ").append(startDate.format(formatter))
                .append(" - ").append(endDate.format(formatter)).append("\n\n");

        report.append("Доходы за период: ").append(totalIncome).append("\n");
        report.append("Расходы за период: ").append(totalExpense).append("\n");
        report.append("Баланс: ").append(totalIncome - totalExpense).append("\n\n");

        report.append("Транзакции:\n");
        for (Transaction t : transactions) {
            report.append("  ").append(t.getType() == Transaction.TransactionType.INCOME ? "Доход" : "Расход")
                    .append(" | ").append(t.getCategory())
                    .append(" | ").append(t.getAmount())
                    .append(" | ").append(t.getTimestamp().format(formatter)).append("\n");
        }

        report.append("\n═══════════════════════════════════════════════════════════\n");

        return report.toString();
    }

    /**
     * Получает карту доходов по категориям.
     */
    private Map<String, Integer> getIncomeByCategoryMap(String username) {
        var wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.INCOME)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingInt(Transaction::getAmount)
                ));
    }

    /**
     * Получает карту расходов по категориям.
     */
    private Map<String, Integer> getExpenseByCategoryMap(String username) {
        var wallet = walletRepository.getOrCreate(username);
        return wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingInt(Transaction::getAmount)
                ));
    }
}

