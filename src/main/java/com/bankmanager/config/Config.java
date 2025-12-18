package com.bankmanager.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Загрузка конфигурации из application.properties
 */
public class Config {
    private static Config instance;
    private Properties properties;

    private Config() {
        properties = new Properties();
        loadProperties();
    }

    /**
     * Получение единственного экземпляра Config
     */
    public static synchronized Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }

    /**
     * Загрузка свойств из файла
     */
    private void loadProperties() {
        try (FileInputStream fis = new FileInputStream("application.properties")) {
            properties.load(fis);
        } catch (IOException e) {
            System.err.println("Ошибка при загрузке конфигурации: " + e.getMessage());
            setDefaults();
        }
    }

    /**
     * Установка значений по умолчанию
     */
    private void setDefaults() {
        properties.setProperty("server.port", "8080");
        properties.setProperty("server.host", "localhost");
        properties.setProperty("db.url", "jdbc:mysql://localhost:3306/bankmanager_db");
        properties.setProperty("db.username", "root");
        properties.setProperty("db.password", "root");
        properties.setProperty("jwt.secret", "BankManagerPro_SuperSecretKey_2025");
        properties.setProperty("jwt.expiration", "3600000");
    }

    // Getters для основных параметров
    public int getServerPort() {
        return Integer.parseInt(properties.getProperty("server.port", "8080"));
    }

    public String getServerHost() {
        return properties.getProperty("server.host", "localhost");
    }

    public String getDatabaseUrl() {
        return properties.getProperty("db.url", "jdbc:mysql://localhost:3306/bankmanager_db");
    }

    public String getDatabaseUsername() {
        return properties.getProperty("db.username", "root");
    }

    public String getDatabasePassword() {
        return properties.getProperty("db.password", "root");
    }

    public String getJwtSecret() {
        return properties.getProperty("jwt.secret", "BankManagerPro_SuperSecretKey_2025");
    }

    public long getJwtExpiration() {
        return Long.parseLong(properties.getProperty("jwt.expiration", "3600000"));
    }

    public String getAppName() {
        return properties.getProperty("app.name", "BankManager Pro");
    }

    public String getAppVersion() {
        return properties.getProperty("app.version", "1.0.0");
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}