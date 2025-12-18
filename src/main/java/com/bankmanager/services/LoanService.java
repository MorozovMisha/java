package com.bankmanager.services;

import com.bankmanager.models.Loan;
import com.bankmanager.models.LoanPayment;
import com.bankmanager.utils.Logger;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LoanService {

    public Loan createLoanApplication(int userId, int accountId, BigDecimal amount,
                                      BigDecimal annualRate, int termMonths) {
        try {
            if (!isValidLoanAmount(amount)) {
                throw new IllegalArgumentException("Сумма кредита должна быть > 0");
            }

            Loan loan = new Loan(userId, accountId, amount, annualRate, termMonths);
            Logger.info("✅ Создана заявка на кредит: " + loan.getId());

            return loan;

        } catch (Exception e) {
            Logger.error("Ошибка при создании заявки на кредит", e);
            return null;
        }
    }

    public List<LoanPayment> generatePaymentSchedule(Loan loan) {
        List<LoanPayment> payments = new ArrayList<>();

        try {
            BigDecimal monthlyRate = loan.getAnnualRate().divide(BigDecimal.valueOf(12), 6, BigDecimal.ROUND_HALF_UP);
            BigDecimal remainingBalance = loan.getAmount();
            LocalDate paymentDate = loan.getIssueDate().plusMonths(1);

            for (int month = 1; month <= loan.getTermMonths(); month++) {
                // Расчет процента на текущий месяц
                BigDecimal interest = remainingBalance.multiply(monthlyRate)
                        .setScale(2, BigDecimal.ROUND_HALF_UP);

                // Расчет основной суммы платежа
                BigDecimal principal = loan.getMonthlyPayment().subtract(interest)
                        .setScale(2, BigDecimal.ROUND_HALF_UP);

                // Итоговый платеж
                BigDecimal totalPayment = loan.getMonthlyPayment()
                        .setScale(2, BigDecimal.ROUND_HALF_UP);

                // Создаем платеж с полным конструктором (5 параметров)
                LoanPayment payment = new LoanPayment(
                        loan.getId(),
                        paymentDate,
                        principal,
                        interest,
                        totalPayment
                );
                payment.setStatus("PENDING");
                payments.add(payment);

                remainingBalance = remainingBalance.subtract(principal);
                paymentDate = paymentDate.plusMonths(1);
            }

            Logger.transaction("📋 Сгенерирован график платежей для кредита " + loan.getId());

        } catch (Exception e) {
            Logger.error("Ошибка при генерации графика платежей", e);
        }

        return payments;
    }

    public void approveLoan(Loan loan) {
        loan.setStatus("APPROVED");
        Logger.info("✅ Кредит одобрен: " + loan.getId());
    }

    public void rejectLoan(Loan loan) {
        loan.setStatus("REJECTED");
        Logger.info("❌ Кредит отклонен: " + loan.getId());
    }

    public void processPeymant(Loan loan, BigDecimal paymentAmount) {
        if (paymentAmount.compareTo(loan.getMonthlyPayment()) >= 0) {
            loan.setRemainingBalance(loan.getRemainingBalance().subtract(paymentAmount));
            Logger.transaction("💳 Платеж по кредиту обработан: " + paymentAmount);
        } else {
            Logger.error("Платеж меньше минимального", new Exception("Invalid payment amount"));
        }
    }

    private boolean isValidLoanAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(BigDecimal.valueOf(1000000)) <= 0;
    }
}
