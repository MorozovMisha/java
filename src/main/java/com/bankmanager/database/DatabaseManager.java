package com.bankmanager.database;

import com.bankmanager.config.Config;
import com.bankmanager.utils.Logger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Менеджер подключения к БД
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {}

    /**
     * Получение единственного экземпляра DatabaseManager
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Инициализация подключения к БД
     */
    public void initialize() throws SQLException {
        try {
            Config config = Config.getInstance();
            String url = config.getDatabaseUrl();
            String username = config.getDatabaseUsername();
            String password = config.getDatabasePassword();

            // Загрузка драйвера MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            connection = DriverManager.getConnection(url, username, password);
            Logger.info("Успешное подключение к БД: " + url);
        } catch (ClassNotFoundException e) {
            Logger.error("MySQL драйвер не найден", e);
            throw new SQLException("Ошибка загрузки MySQL драйвера", e);
        } catch (SQLException e) {
            Logger.error("Ошибка подключения к БД", e);
            throw e;
        }
    }

    /**
     * Получение подключения
     */
    public Connection getConnection() {
        if (connection == null) {
            try {
                initialize();
            } catch (SQLException e) {
                Logger.error("Не удалось инициализировать БД", e);
            }
        }
        return connection;
    }

    /**
     * Закрытие подключения
     */
    public void close() {
        if (connection != null) {
            try {
                connection.close();
                Logger.info("Подключение к БД закрыто");
            } catch (SQLException e) {
                Logger.error("Ошибка при закрытии подключения", e);
            }
        }
    }

    /**
     * Проверка подключения к БД
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}