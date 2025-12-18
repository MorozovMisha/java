package com.bankmanager.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Loan {
    private int id;
    private int userId;
    private int accountId;
    private BigDecimal amount;
    private BigDecimal annualRate;
    private int termMonths;
    private String status;
    private BigDecimal remainingBalance;
    private BigDecimal monthlyPayment;
    private LocalDate issueDate;

    // Constructors
    public Loan() {}

    public Loan(int userId, int accountId, BigDecimal amount,
                BigDecimal annualRate, int termMonths) {
        this.userId = userId;
        this.accountId = accountId;
        this.amount = amount;
        this.annualRate = annualRate;
        this.termMonths = termMonths;
        this.status = "PENDING";
        this.remainingBalance = amount;
        this.issueDate = LocalDate.now();

        // Расчет аннуитетного платежа: A = P * r * (1+r)^n / ((1+r)^n - 1)
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(12), 6, BigDecimal.ROUND_HALF_UP);
        BigDecimal numerator = monthlyRate.multiply(BigDecimal.ONE.add(monthlyRate).pow(termMonths));
        BigDecimal denominator = BigDecimal.ONE.add(monthlyRate).pow(termMonths).subtract(BigDecimal.ONE);
        this.monthlyPayment = amount.multiply(numerator.divide(denominator, 2, BigDecimal.ROUND_HALF_UP));
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getAnnualRate() { return annualRate; }
    public void setAnnualRate(BigDecimal annualRate) { this.annualRate = annualRate; }

    public int getTermMonths() { return termMonths; }
    public void setTermMonths(int termMonths) { this.termMonths = termMonths; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; }

    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    public void setMonthlyPayment(BigDecimal monthlyPayment) { this.monthlyPayment = monthlyPayment; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
}
