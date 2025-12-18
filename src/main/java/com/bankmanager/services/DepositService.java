package com.bankmanager.services;

import com.bankmanager.models.Deposit;
import com.bankmanager.utils.Logger;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DepositService {

    public Deposit createDeposit(int userId, int accountId, BigDecimal initialAmount,
                                 BigDecimal annualRate, int termDays) {
        try {
            if (!isValidDepositAmount(initialAmount)) {
                throw new IllegalArgumentException("Сумма депозита должна быть > 0");
            }

            Deposit deposit = new Deposit(userId, accountId, initialAmount, annualRate, termDays);
            Logger.info("✅ Депозит открыт: " + deposit.getId());

            return deposit;

        } catch (Exception e) {
            Logger.error("Ошибка при открытии депозита", e);
            return null;
        }
    }

    public void calculateInterest(Deposit deposit) {
        try {
            // Расчет процентов: I = P * r * t
            // где P - сумма, r - годовая ставка, t - время в годах
            BigDecimal timeInYears = BigDecimal.valueOf(deposit.getTermDays())
                    .divide(BigDecimal.valueOf(365), 6, BigDecimal.ROUND_HALF_UP);

            BigDecimal interest = deposit.getInitialAmount()
                    .multiply(deposit.getAnnualRate())
                    .multiply(timeInYears)
                    .setScale(2, BigDecimal.ROUND_HALF_UP);

            deposit.setAccumulatedInterest(interest);
            deposit.setCurrentBalance(deposit.getInitialAmount().add(interest));

            Logger.transaction("💰 Проценты по депозиту рассчитаны: " + interest);

        } catch (Exception e) {
            Logger.error("Ошибка при расчете процентов", e);
        }
    }

    public void closeDeposit(Deposit deposit) {
        try {
            if ("ACTIVE".equals(deposit.getStatus())) {
                calculateInterest(deposit);
                deposit.setStatus("CLOSED");
                Logger.info("✅ Депозит закрыт: " + deposit.getId());
            }
        } catch (Exception e) {
            Logger.error("Ошибка при закрытии депозита", e);
        }
    }

    public void renewDeposit(Deposit deposit) {
        try {
            deposit.setMaturityDate(LocalDate.now().plusDays(deposit.getTermDays()));
            deposit.setStatus("ACTIVE");
            deposit.setAccumulatedInterest(BigDecimal.ZERO);
            Logger.info("✅ Депозит продлен: " + deposit.getId());
        } catch (Exception e) {
            Logger.error("Ошибка при продлении депозита", e);
        }
    }

    private boolean isValidDepositAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(BigDecimal.valueOf(100000000)) <= 0;
    }
}
