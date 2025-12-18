package com.bankmanager.services;

import com.bankmanager.models.Transaction;
import com.bankmanager.utils.Logger;
import java.math.BigDecimal;
import java.util.UUID;

public class PaymentService {

    public Transaction performTransfer(int fromAccountId, int toAccountId, BigDecimal amount,
                                       String description, String transactionType) {
        try {
            if (!isValidTransferAmount(amount)) {
                throw new IllegalArgumentException("Сумма перевода должна быть > 0");
            }

            // Создаем транзакцию с полным конструктором (5 параметров)
            Transaction transaction = new Transaction(
                    fromAccountId,
                    toAccountId,
                    transactionType,
                    amount,
                    description
            );

            transaction.setStatus("COMPLETED");
            transaction.setReferenceId(UUID.randomUUID().toString());

            Logger.transaction("💸 Перевод выполнен: " + amount + " от счета " + fromAccountId
                    + " на счет " + toAccountId);

            return transaction;

        } catch (Exception e) {
            Logger.error("Ошибка при выполнении перевода", e);
            return null;
        }
    }

    public Transaction depositToAccount(int accountId, BigDecimal amount, String description) {
        try {
            // Пополнение счета (0 -> accountId)
            Transaction transaction = new Transaction(
                    0,
                    accountId,
                    "DEPOSIT",
                    amount,
                    description
            );

            transaction.setStatus("COMPLETED");
            transaction.setReferenceId(UUID.randomUUID().toString());

            Logger.transaction("💰 Пополнение счета: " + amount);

            return transaction;

        } catch (Exception e) {
            Logger.error("Ошибка при пополнении счета", e);
            return null;
        }
    }

    public Transaction withdrawFromAccount(int accountId, BigDecimal amount, String description) {
        try {
            // Снятие со счета (accountId -> 0)
            Transaction transaction = new Transaction(
                    accountId,
                    0,
                    "WITHDRAWAL",
                    amount,
                    description
            );

            transaction.setStatus("COMPLETED");
            transaction.setReferenceId(UUID.randomUUID().toString());

            Logger.transaction("🏧 Снятие со счета: " + amount);

            return transaction;

        } catch (Exception e) {
            Logger.error("Ошибка при снятии со счета", e);
            return null;
        }
    }

    private boolean isValidTransferAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(BigDecimal.valueOf(10000000)) <= 0;
    }
}
