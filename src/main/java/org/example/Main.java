package org.example;

import org.example.cli.CLI;
import org.example.config.AppConfig;
import org.example.repository.UserRepository;
import org.example.repository.WalletRepository;
import org.example.service.*;
import org.example.util.FileManager;

/**
 * Главный класс приложения.
 * Инициализирует все компоненты системы и запускает CLI интерфейс.
 */
public class Main {
    public static void main(String[] args) {
        // Инициализация конфигурации
        AppConfig.getInstance();

        // Инициализация репозиториев
        UserRepository userRepository = new UserRepository();
        WalletRepository walletRepository = new WalletRepository();

        // Инициализация утилит
        FileManager fileManager = new FileManager();

        // Инициализация сервисов
        UserService userService = new UserService(userRepository);
        WalletService walletService = new WalletService(walletRepository, fileManager);
        TransactionService transactionService = new TransactionService(walletRepository);
        BudgetService budgetService = new BudgetService(walletRepository);
        NotificationService notificationService = new NotificationService(
                walletRepository, transactionService, budgetService);
        ReportService reportService = new ReportService(
                walletRepository, transactionService, budgetService);

        // Запуск CLI
        CLI cli = new CLI(
                userService,
                walletService,
                transactionService,
                budgetService,
                notificationService,
                reportService,
                fileManager
        );

        // Добавляем shutdown hook для корректного завершения
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (userService.isAuthenticated()) {
                try {
                    String username = userService.getCurrentUser().get().getUsername();
                    walletService.saveWallet(username);
                    System.out.println("\nДанные сохранены при завершении работы.");
                } catch (Exception e) {
                    System.err.println("Ошибка при сохранении данных: " + e.getMessage());
                }
            }
        }));

        try {
            cli.run();
        } catch (Exception e) {
            System.err.println("Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
