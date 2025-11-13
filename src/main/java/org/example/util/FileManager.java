package org.example.util;

import com.google.gson.*;
import org.example.config.AppConfig;
import org.example.model.*;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Утилита для работы с файлами: сохранение/загрузка данных и экспорт/импорт отчетов.
 */
public class FileManager {
    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            return LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
    }

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    private final AppConfig config;

    public FileManager() {
        this.config = AppConfig.getInstance();
        createDirectories();
    }

    private void createDirectories() {
        try {
            Files.createDirectories(Paths.get(config.getDataDirectory()));
            Files.createDirectories(Paths.get(config.getExportDirectory()));
        } catch (IOException e) {
            System.err.println("Ошибка создания директорий: " + e.getMessage());
        }
    }

    /**
     * Сохраняет кошелек пользователя в файл.
     * 
     * @param wallet кошелек для сохранения
     */
    public void saveWallet(Wallet wallet) {
        try {
            Path filePath = Paths.get(config.getDataDirectory(), wallet.getUsername() + ".json");
            String json = gson.toJson(wallet);
            Files.write(filePath, json.getBytes());
        } catch (IOException e) {
            System.err.println("Ошибка сохранения кошелька: " + e.getMessage());
        }
    }

    /**
     * Загружает кошелек пользователя из файла.
     * 
     * @param username имя пользователя
     * @return Optional с кошельком, если файл найден и загружен
     */
    public Optional<Wallet> loadWallet(String username) {
        try {
            Path filePath = Paths.get(config.getDataDirectory(), username + ".json");
            if (!Files.exists(filePath)) {
                return Optional.empty();
            }
            String json = new String(Files.readAllBytes(filePath));
            Wallet wallet = gson.fromJson(json, Wallet.class);
            return Optional.ofNullable(wallet);
        } catch (IOException e) {
            System.err.println("Ошибка загрузки кошелька: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Экспортирует данные кошелька в CSV файл.
     * 
     * @param wallet кошелек для экспорта
     * @param filename имя файла
     */
    public void exportToCSV(Wallet wallet, String filename) {
        try {
            Path filePath = Paths.get(config.getExportDirectory(), filename);
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath.toFile()))) {
                // Заголовки
                writer.println("Тип,Категория,Сумма,Дата,Время");
                
                // Транзакции
                for (Transaction t : wallet.getTransactions()) {
                    writer.printf("%s,%s,%d,%s,%s%n",
                            t.getType() == Transaction.TransactionType.INCOME ? "Доход" : "Расход",
                            t.getCategory(),
                            t.getAmount(),
                            t.getTimestamp().toLocalDate(),
                            t.getTimestamp().toLocalTime());
                }
            }
            System.out.println("Данные экспортированы в CSV: " + filePath);
        } catch (IOException e) {
            System.err.println("Ошибка экспорта в CSV: " + e.getMessage());
        }
    }

    /**
     * Экспортирует данные кошелька в JSON файл.
     * 
     * @param wallet кошелек для экспорта
     * @param filename имя файла
     */
    public void exportToJSON(Wallet wallet, String filename) {
        try {
            Path filePath = Paths.get(config.getExportDirectory(), filename);
            String json = gson.toJson(wallet);
            Files.write(filePath, json.getBytes());
            System.out.println("Данные экспортированы в JSON: " + filePath);
        } catch (IOException e) {
            System.err.println("Ошибка экспорта в JSON: " + e.getMessage());
        }
    }

    /**
     * Импортирует данные из JSON файла в кошелек.
     * 
     * @param filename имя файла
     * @return Optional с кошельком, если файл найден и загружен
     */
    public Optional<Wallet> importFromJSON(String filename) {
        try {
            Path filePath = Paths.get(config.getExportDirectory(), filename);
            if (!Files.exists(filePath)) {
                System.err.println("Файл не найден: " + filePath);
                return Optional.empty();
            }
            String json = new String(Files.readAllBytes(filePath));
            Wallet wallet = gson.fromJson(json, Wallet.class);
            return Optional.ofNullable(wallet);
        } catch (IOException e) {
            System.err.println("Ошибка импорта из JSON: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Сохраняет отчет в текстовый файл.
     * 
     * @param content содержимое отчета
     * @param filename имя файла
     */
    public void saveReportToFile(String content, String filename) {
        try {
            Path filePath = Paths.get(config.getExportDirectory(), filename);
            Files.write(filePath, content.getBytes());
            System.out.println("Отчет сохранен в файл: " + filePath);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения отчета: " + e.getMessage());
        }
    }
}

