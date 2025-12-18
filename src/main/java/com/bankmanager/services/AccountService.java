package com.bankmanager.services;

import com.bankmanager.models.Account;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Сервис управления счетами
 */
public class AccountService {

    /**
     * Генерирование номера счета
     */
    public String generateAccountNumber() {
        // Формат: 40817810XXXXXXXXXX (20 цифр)
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        return "40817810" + random + "01";
    }

    /**
     * Создание нового счета
     */
    public Account createAccount(int userId, String accountType, String currency) {
        if (!isValidAccountType(accountType)) {
            throw new IllegalArgumentException("Неверный тип счета");
        }
        if (!isValidCurrency(currency)) {
            throw new IllegalArgumentException("Неподдерживаемая валюта");
        }

        String accountNumber = generateAccountNumber();
        return new Account(userId, accountNumber, accountType, currency);
    }

    /**
     * Проверка типа счета
     */
    private boolean isValidAccountType(String type) {
        return "CHECKING".equals(type) || "SAVINGS".equals(type);
    }

    /**
     * Проверка валюты
     */
    private boolean isValidCurrency(String currency) {
        return "RUB".equals(currency) || "USD".equals(currency) || "EUR".equals(currency);
    }

    /**
     * Пополнение счета
     */
    public void deposit(Account account, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Счет неактивен");
        }
        account.setBalance(account.getBalance().add(amount));
    }

    /**
     * Снятие со счета
     */
    public void withdraw(Account account, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Недостаточно средств");
        }
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Счет неактивен");
        }
        account.setBalance(account.getBalance().subtract(amount));
    }
}