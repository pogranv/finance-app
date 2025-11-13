package org.example.cli;

import org.example.model.Transaction;
import org.example.model.Wallet;
import org.example.service.*;
import org.example.util.FileManager;
import org.example.util.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Консольный интерфейс пользователя (CLI).
 * Обрабатывает команды пользователя и взаимодействует с сервисами.
 */
public class CLI {
    private final UserService userService;
    private final WalletService walletService;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final NotificationService notificationService;
    private final ReportService reportService;
    private final FileManager fileManager;
    private final Scanner scanner;

    /**
     * Создает новый CLI интерфейс.
     */
    public CLI(UserService userService,
              WalletService walletService,
              TransactionService transactionService,
              BudgetService budgetService,
              NotificationService notificationService,
              ReportService reportService,
              FileManager fileManager) {
        this.userService = userService;
        this.walletService = walletService;
        this.transactionService = transactionService;
        this.budgetService = budgetService;
        this.notificationService = notificationService;
        this.reportService = reportService;
        this.fileManager = fileManager;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Запускает основной цикл обработки команд пользователя.
     */
    public void run() {
        printWelcome();

        while (true) {
            try {
                if (!userService.isAuthenticated()) {
                    handleAuth();
                } else {
                    System.out.print("\n> ");
                    String command = scanner.nextLine().trim();

                    if (command.isEmpty()) {
                        continue;
                    }

                    String[] parts = command.split("\\s+", 2);
                    String cmd = parts[0].toLowerCase();
                    String args = parts.length > 1 ? parts[1] : "";

                    try {
                        switch (cmd) {
                            case "income":
                                handleIncome(args);
                                break;
                            case "expense":
                                handleExpense(args);
                                break;
                            case "budget":
                                handleBudget(args);
                                break;
                            case "report":
                                handleReport(args);
                                break;
                            case "export":
                                handleExport(args);
                                break;
                            case "import":
                                handleImport(args);
                                break;
                            case "categories":
                                handleCategories();
                                break;
                            case "edit-budget":
                                handleEditBudget(args);
                                break;
                            case "delete-budget":
                                handleDeleteBudget(args);
                                break;
                            case "logout":
                                handleLogout();
                                break;
                            case "help":
                                printHelp();
                                break;
                            case "exit":
                                handleExit();
                                return;
                            default:
                                System.out.println("Неизвестная команда. Введите 'help' для справки.");
                        }
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            } catch (java.util.NoSuchElementException e) {
                System.out.println("\nВвод прерван. Завершение работы.");
                handleExit();
                break;
            }
        }
    }

    private void printWelcome() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║      Система управления личными финансами                ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void handleAuth() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("Для начала работы необходимо авторизоваться");
        System.out.println("═══════════════════════════════════════════════════════════\n");
        System.out.println("1. Войти (login)");
        System.out.println("2. Зарегистрироваться (register)");
        System.out.print("Выберите действие (введите 'login' или 'register'): ");

        String choice = scanner.nextLine().trim().toLowerCase();
        if (choice.equals("login")) {
            handleLogin();
        } else if (choice.equals("register")) {
            handleRegister();
        } else {
            System.out.println("Неверный выбор.");
        }
    }

    private void handleLogin() {
        System.out.print("Логин: ");
        String username = scanner.nextLine().trim();
        System.out.print("Пароль: ");
        String password = scanner.nextLine().trim();

        try {
            userService.login(username, password);
            walletService.getOrCreateWallet(username); // Загружаем кошелек
            System.out.println("\nУспешный вход!");
            System.out.println("Добро пожаловать, " + username + "!");
            printHelp();
            
            // Проверяем оповещения
            List<String> notifications = notificationService.checkBudgetStatus(username);
            if (!notifications.isEmpty()) {
                System.out.println("\nОПОВЕЩЕНИЯ:");
                notifications.forEach(System.out::println);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка входа: " + e.getMessage());
        }
    }

    private void handleRegister() {
        System.out.print("Логин: ");
        String username = scanner.nextLine().trim();
        System.out.print("Пароль: ");
        String password = scanner.nextLine().trim();

        try {
            userService.register(username, password);
            System.out.println("\nРегистрация успешна!");
            System.out.println("Теперь войдите в систему.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка регистрации: " + e.getMessage());
        }
    }

    private void handleIncome(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: income <категория> <сумма>");
            System.out.println("Пример: income Зарплата 50000");
            return;
        }

        String[] parts = args.split("\\s+", 2);
        if (parts.length < 2) {
            System.out.println("Ошибка: укажите категорию и сумму");
            return;
        }

        String category = parts[0];
        Optional<Integer> amountOpt = Validator.parseAmount(parts[1]);

        if (amountOpt.isEmpty()) {
            System.out.println("Ошибка: некорректная сумма");
            return;
        }

        int amount = amountOpt.get();
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            Transaction transaction = transactionService.addIncome(username, category, amount);
            System.out.println("\nДоход добавлен!");
            System.out.println("  Категория: " + category);
            System.out.println("  Сумма: " + amount);
            
            // Проверяем оповещения
            List<String> notifications = notificationService.checkAfterTransaction(username, transaction);
            if (!notifications.isEmpty()) {
                System.out.println("\nОПОВЕЩЕНИЯ:");
                notifications.forEach(System.out::println);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleExpense(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: expense <категория> <сумма>");
            System.out.println("Пример: expense Еда 500");
            return;
        }

        String[] parts = args.split("\\s+", 2);
        if (parts.length < 2) {
            System.out.println("Ошибка: укажите категорию и сумму");
            return;
        }

        String category = parts[0];
        Optional<Integer> amountOpt = Validator.parseAmount(parts[1]);

        if (amountOpt.isEmpty()) {
            System.out.println("Ошибка: некорректная сумма");
            return;
        }

        int amount = amountOpt.get();
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            Transaction transaction = transactionService.addExpense(username, category, amount);
            System.out.println("\nРасход добавлен!");
            System.out.println("  Категория: " + category);
            System.out.println("  Сумма: " + amount);
            
            // Проверяем оповещения
            List<String> notifications = notificationService.checkAfterTransaction(username, transaction);
            if (!notifications.isEmpty()) {
                System.out.println("\nОПОВЕЩЕНИЯ:");
                notifications.forEach(System.out::println);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleBudget(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: budget <категория> <лимит>");
            System.out.println("Пример: budget Еда 4000");
            return;
        }

        String[] parts = args.split("\\s+", 2);
        if (parts.length < 2) {
            System.out.println("Ошибка: укажите категорию и лимит");
            return;
        }

        String category = parts[0];
        Optional<Integer> limitOpt = Validator.parseAmount(parts[1]);

        if (limitOpt.isEmpty()) {
            System.out.println("Ошибка: некорректный лимит");
            return;
        }

        int limit = limitOpt.get();
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            budgetService.setBudget(username, category, limit);
            System.out.println("\nБюджет установлен!");
            System.out.println("  Категория: " + category);
            System.out.println("  Лимит: " + limit);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleEditBudget(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: edit-budget <категория> <новый_лимит>");
            return;
        }

        String[] parts = args.split("\\s+", 2);
        if (parts.length < 2) {
            System.out.println("Ошибка: укажите категорию и новый лимит");
            return;
        }

        String category = parts[0];
        Optional<Integer> newLimitOpt = Validator.parseAmount(parts[1]);

        if (newLimitOpt.isEmpty()) {
            System.out.println("Ошибка: некорректный лимит");
            return;
        }

        int newLimit = newLimitOpt.get();
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            budgetService.updateBudget(username, category, newLimit);
            System.out.println("\nБюджет обновлен!");
            System.out.println("  Категория: " + category);
            System.out.println("  Новый лимит: " + newLimit);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleDeleteBudget(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: delete-budget <категория>");
            return;
        }

        String category = args.trim();
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            boolean success = budgetService.removeBudget(username, category);
            if (success) {
                System.out.println("\nБюджет удален!");
            } else {
                System.out.println("Ошибка: бюджет для категории '" + category + "' не найден");
            }
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleReport(String args) {
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            
            if (args.isEmpty()) {
                // Полный отчет
                String report = reportService.generateFullReport(username);
                System.out.println("\n" + report);
                
                // Спрашиваем, сохранить ли в файл
                System.out.print("Сохранить отчет в файл? (y/n): ");
                String save = scanner.nextLine().trim().toLowerCase();
                if (save.equals("y") || save.equals("yes")) {
                    String filename = "report_" + username + "_" + 
                            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
                    fileManager.saveReportToFile(report, filename);
                }
            } else if (args.startsWith("categories ")) {
                // Отчет по категориям
                String categoriesStr = args.substring("categories ".length());
                List<String> categories = Arrays.stream(categoriesStr.split(","))
                        .map(String::trim)
                        .collect(Collectors.toList());
                String report = reportService.generateReportByCategories(username, categories);
                System.out.println("\n" + report);
            } else if (args.startsWith("period ")) {
                // Отчет за период
                String periodStr = args.substring("period ".length());
                String[] dates = periodStr.split("\\s+");
                if (dates.length < 2) {
                    System.out.println("Использование: report period <начало> <конец>");
                    System.out.println("Формат даты: yyyy-MM-dd или yyyy-MM-dd HH:mm");
                    return;
                }
                try {
                    LocalDateTime start = parseDateTime(dates[0]);
                    LocalDateTime end = parseDateTime(dates[1]);
                    if (end.isBefore(start)) {
                        System.out.println("Ошибка: конечная дата должна быть позже начальной");
                        return;
                    }
                    String report = reportService.generateReportByPeriod(username, start, end);
                    System.out.println("\n" + report);
                } catch (DateTimeParseException e) {
                    System.out.println("Ошибка: некорректный формат даты");
                }
            } else {
                System.out.println("Неизвестный тип отчета. Используйте:");
                System.out.println("  report - полный отчет");
                System.out.println("  report categories <категория1,категория2,...> - отчет по категориям");
                System.out.println("  report period <начало> <конец> - отчет за период");
            }
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private LocalDateTime parseDateTime(String dateStr) {
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        try {
            return LocalDateTime.parse(dateStr, formatter1);
        } catch (DateTimeParseException e1) {
            try {
                return LocalDate.parse(dateStr, formatter2).atStartOfDay();
            } catch (DateTimeParseException e2) {
                throw new DateTimeParseException("Не удалось распарсить дату", dateStr, 0);
            }
        }
    }

    private void handleExport(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: export <формат> [имя_файла]");
            System.out.println("Форматы: csv, json");
            System.out.println("Пример: export csv my_report.csv");
            return;
        }

        String[] parts = args.split("\\s+", 2);
        String format = parts[0].toLowerCase();
        String filename = parts.length > 1 ? parts[1] : null;

        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            var walletOpt = walletService.getWallet(username);
            if (walletOpt.isEmpty()) {
                System.out.println("Ошибка: кошелек не найден");
                return;
            }

            if (filename == null) {
                filename = "export_" + username + "_" + 
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            }

            if (format.equals("csv")) {
                if (!filename.endsWith(".csv")) {
                    filename += ".csv";
                }
                fileManager.exportToCSV(walletOpt.get(), filename);
            } else if (format.equals("json")) {
                if (!filename.endsWith(".json")) {
                    filename += ".json";
                }
                fileManager.exportToJSON(walletOpt.get(), filename);
            } else {
                System.out.println("Ошибка: неизвестный формат. Используйте csv или json");
            }
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleImport(String args) {
        if (args.isEmpty()) {
            System.out.println("Использование: import <имя_файла>");
            System.out.println("Пример: import my_data.json");
            return;
        }

        String filename = args.trim();
        if (!filename.endsWith(".json")) {
            filename += ".json";
        }

        Optional<Wallet> importedWalletOpt = fileManager.importFromJSON(filename);
        if (importedWalletOpt.isPresent()) {
            try {
                String currentUsername = userService.getCurrentUserOrThrow().getUsername();
                Wallet importedWallet = importedWalletOpt.get();
                String importedUsername = importedWallet.getUsername();
                
                // Проверяем, принадлежит ли импортированный кошелек текущему пользователю
                if (!importedUsername.equals(currentUsername)) {
                    System.out.println("\nВНИМАНИЕ: Импортируемый кошелек принадлежит другому пользователю!");
                    System.out.println("  Владелец импортируемого кошелька: " + importedUsername);
                    System.out.println("  Ваш текущий пользователь: " + currentUsername);
                    System.out.print("\nВы уверены, что хотите импортировать чужой кошелек? (y/n): ");
                    
                    String confirmation = scanner.nextLine().trim().toLowerCase();
                    if (!confirmation.equals("y") && !confirmation.equals("yes")) {
                        System.out.println("Импорт отменен.");
                        return;
                    }
                }
                
                Wallet currentWallet = walletService.getOrCreateWallet(currentUsername);
                
                // Очищаем текущий кошелек перед импортом
                currentWallet.clearTransactions();
                currentWallet.clearCategories();
                currentWallet.clearBudgets();
                
                // Копируем данные из импортированного кошелька в текущий
                for (var t : importedWallet.getTransactions()) {
                    currentWallet.addTransaction(t);
                }
                for (var c : importedWallet.getCategories()) {
                    currentWallet.addCategory(c);
                }
                for (var b : importedWallet.getBudgets()) {
                    currentWallet.addOrUpdateBudget(b);
                }
                
                System.out.println("\n✓ Данные импортированы!");
                System.out.println("  Транзакций: " + importedWallet.getTransactions().size());
                System.out.println("  Категорий: " + importedWallet.getCategories().size());
                System.out.println("  Бюджетов: " + importedWallet.getBudgets().size());
            } catch (IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void handleCategories() {
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            var walletOpt = walletService.getWallet(username);
            if (walletOpt.isEmpty()) {
                System.out.println("Ошибка: кошелек не найден");
                return;
            }

            var categories = walletOpt.get().getCategories();
            if (categories.isEmpty()) {
                System.out.println("У вас пока нет категорий.");
            } else {
                System.out.println("\nВаши категории:");
                for (var category : categories) {
                    System.out.println("  - " + category.getName());
                }
            }
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleLogout() {
        try {
            String username = userService.getCurrentUserOrThrow().getUsername();
            walletService.saveWallet(username);
            userService.logout();
            System.out.println("\nВы вышли из системы. Данные сохранены.");
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleExit() {
        if (userService.isAuthenticated()) {
            try {
                String username = userService.getCurrentUserOrThrow().getUsername();
                walletService.saveWallet(username);
                System.out.println("\nДанные сохранены. До свидания!");
            } catch (IllegalStateException e) {
                System.out.println("\nДо свидания!");
            }
        } else {
            System.out.println("\nДо свидания!");
        }
    }

    private void printHelp() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("                        СПРАВКА");
        System.out.println("═══════════════════════════════════════════════════════════\n");
        System.out.println("Управление транзакциями:");
        System.out.println("  income <категория> <сумма>     - Добавить доход");
        System.out.println("  expense <категория> <сумма>    - Добавить расход\n");
        
        System.out.println("Управление бюджетами:");
        System.out.println("  budget <категория> <лимит>     - Установить бюджет для категории");
        System.out.println("  edit-budget <категория> <лимит> - Изменить бюджет");
        System.out.println("  delete-budget <категория>       - Удалить бюджет\n");
        
        System.out.println("Отчеты:");
        System.out.println("  report                          - Полный финансовый отчет");
        System.out.println("  report categories <кат1,кат2>  - Отчет по выбранным категориям");
        System.out.println("  report period <дата1> <дата2>   - Отчет за период (формат: yyyy-MM-dd)\n");
        
        System.out.println("Экспорт/Импорт:");
        System.out.println("  export <csv|json> [файл]       - Экспортировать данные");
        System.out.println("  import <файл>                   - Импортировать данные\n");
        
        System.out.println("Прочее:");
        System.out.println("  categories                     - Показать все категории");
        System.out.println("  logout                          - Выйти из системы");
        System.out.println("  help                            - Показать эту справку");
        System.out.println("  exit                            - Выход из программы\n");
        
        System.out.println("Примеры:");
        System.out.println("  income Зарплата 50000");
        System.out.println("  expense Еда 500");
        System.out.println("  budget Еда 4000");
        System.out.println("  report");
        System.out.println("  export csv my_report.csv");
        System.out.println("═══════════════════════════════════════════════════════════\n");
    }
}

