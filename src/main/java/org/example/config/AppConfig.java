package org.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Класс конфигурации приложения.
 * Реализует паттерн Singleton для единой точки доступа к настройкам.
 */
public class AppConfig {
    private String dataDirectory;
    private String exportDirectory;
    private double warningThreshold; // Порог предупреждения (например, 0.8 = 80%)

    private static AppConfig instance;

    /**
     * Приватный конструктор для реализации паттерна Singleton.
     */
    private AppConfig() {
        loadConfig();
    }

    /**
     * Возвращает единственный экземпляр конфигурации (Singleton).
     * 
     * @return экземпляр AppConfig
     */
    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private void loadConfig() {
        Properties props = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (inputStream == null) {
                setDefaults();
                return;
            }

            props.load(inputStream);
            this.dataDirectory = props.getProperty("dataDirectory", "data");
            this.exportDirectory = props.getProperty("exportDirectory", "exports");
            this.warningThreshold = Double.parseDouble(props.getProperty("warningThreshold", "0.8"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("Ошибка загрузки конфигурации: " + e.getMessage());
            setDefaults();
        }
    }

    private void setDefaults() {
        this.dataDirectory = "data";
        this.exportDirectory = "exports";
        this.warningThreshold = 0.8;
    }

    public String getDataDirectory() {
        return dataDirectory;
    }

    public String getExportDirectory() {
        return exportDirectory;
    }

    public double getWarningThreshold() {
        return warningThreshold;
    }
}

