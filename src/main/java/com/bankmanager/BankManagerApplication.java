package com.bankmanager;

import com.bankmanager.server.HttpServerManager;
import com.bankmanager.utils.Logger;

public class BankManagerApplication {
    public static void main(String[] args) {
        try {
            Logger.info("🚀 Запуск BankManager Pro v1.0.0");

            // Запуск HTTP сервера на порту 8080
            HttpServerManager serverManager = new HttpServerManager(8080);
            serverManager.start();

            Logger.info("✅ Приложение готово к работе");
            Logger.info("📍 Перейдите на http://localhost:8080");

            // Keep server running
            Thread.currentThread().join();

        } catch (Exception e) {
            Logger.error("❌ Критическая ошибка при запуске приложения", e);
            System.exit(1);
        }
    }
}
