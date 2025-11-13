package org.example.service;

import org.example.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    private WalletRepository walletRepository;
    private TransactionService transactionService;
    private BudgetService budgetService;
    private ReportService reportService;
    private String username;

    @BeforeEach
    void setUp() {
        walletRepository = new WalletRepository();
        transactionService = new TransactionService(walletRepository);
        budgetService = new BudgetService(walletRepository);
        reportService = new ReportService(walletRepository, transactionService, budgetService);
        username = "testuser";
    }

    @Test
    void testGenerateFullReport() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addIncome(username, "Бонус", 10000);
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Транспорт", 1000);
        transactionService.addExpense(username, "Еда", 300);
        budgetService.setBudget(username, "Еда", 4000);
        
        String report = reportService.generateFullReport(username);
        
        assertNotNull(report);
        assertTrue(report.contains("ФИНАНСОВЫЙ ОТЧЕТ"));
        assertTrue(report.contains("50000") || report.contains("60000")); // Общий доход
        assertTrue(report.contains("Еда"));
        assertTrue(report.contains("Транспорт"));
        assertTrue(report.contains("Бюджет по категориям"));
    }

    @Test
    void testGenerateFullReportEmpty() {
        String report = reportService.generateFullReport(username);
        
        assertNotNull(report);
        assertTrue(report.contains("ФИНАНСОВЫЙ ОТЧЕТ"));
        assertTrue(report.contains("Общий доход: 0"));
        assertTrue(report.contains("Общие расходы: 0"));
    }

    @Test
    void testGenerateReportByCategories() {
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addExpense(username, "Еда", 500);
        transactionService.addExpense(username, "Транспорт", 1000);
        transactionService.addExpense(username, "Развлечения", 2000);
        budgetService.setBudget(username, "Еда", 4000);
        
        List<String> categories = List.of("Еда", "Транспорт");
        String report = reportService.generateReportByCategories(username, categories);
        
        assertNotNull(report);
        assertTrue(report.contains("ОТЧЕТ ПО ВЫБРАННЫМ КАТЕГОРИЯМ"));
        assertTrue(report.contains("Еда"));
        assertTrue(report.contains("Транспорт"));
        assertFalse(report.contains("Развлечения"));
    }

    @Test
    void testGenerateReportByCategoriesMissing() {
        transactionService.addExpense(username, "Еда", 500);
        
        List<String> categories = List.of("Еда", "Несуществующая");
        String report = reportService.generateReportByCategories(username, categories);
        
        assertNotNull(report);
        assertTrue(report.contains("Категории не найдены"));
        assertTrue(report.contains("Несуществующая"));
    }

    @Test
    void testGenerateReportByPeriod() {
        LocalDateTime start = LocalDateTime.now().minusDays(5);
        LocalDateTime end = LocalDateTime.now().plusDays(1);
        
        transactionService.addIncome(username, "Зарплата", 50000);
        transactionService.addExpense(username, "Еда", 500);
        
        String report = reportService.generateReportByPeriod(username, start, end);
        
        assertNotNull(report);
        assertTrue(report.contains("ОТЧЕТ ЗА ПЕРИОД"));
        assertTrue(report.contains("Период:"));
    }

    @Test
    void testGenerateReportByPeriodEmpty() {
        LocalDateTime start = LocalDateTime.now().minusDays(30);
        LocalDateTime end = LocalDateTime.now().minusDays(20);
        
        transactionService.addIncome(username, "Зарплата", 50000);
        
        String report = reportService.generateReportByPeriod(username, start, end);
        
        assertNotNull(report);
        assertTrue(report.contains("Доходы за период: 0"));
        assertTrue(report.contains("Расходы за период: 0"));
    }

    @Test
    void testGenerateFullReportWithBudgets() {
        transactionService.addExpense(username, "Еда", 100);
        budgetService.setBudget(username, "Еда", 4000);
        transactionService.addExpense(username, "Еда", 500);
        
        String report = reportService.generateFullReport(username);
        
        assertNotNull(report);
        assertTrue(report.contains("Бюджет по категориям"));
        assertTrue(report.contains("Оставшийся бюджет"));
    }

    @Test
    void testGenerateReportByCategoriesWithBudgets() {
        transactionService.addExpense(username, "Еда", 100);
        budgetService.setBudget(username, "Еда", 4000);
        transactionService.addExpense(username, "Еда", 500);
        
        List<String> categories = List.of("Еда");
        String report = reportService.generateReportByCategories(username, categories);
        
        assertNotNull(report);
        assertTrue(report.contains("Бюджет:"));
        assertTrue(report.contains("Осталось:"));
    }
}

