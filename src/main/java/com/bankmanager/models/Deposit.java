package com.bankmanager.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Deposit {
    private int id;
    private int userId;
    private int accountId;
    private BigDecimal initialAmount;
    private BigDecimal annualRate;
    private int termDays;
    private BigDecimal currentBalance;
    private BigDecimal accumulatedInterest;
    private String status;
    private LocalDate maturityDate;
    private LocalDateTime createdAt;

    // Constructors
    public Deposit() {
        this.createdAt = LocalDateTime.now();
    }

    public Deposit(int userId, int accountId, BigDecimal initialAmount,
                   BigDecimal annualRate, int termDays) {
        this.userId = userId;
        this.accountId = accountId;
        this.initialAmount = initialAmount;
        this.annualRate = annualRate;
        this.termDays = termDays;
        this.currentBalance = initialAmount;
        this.accumulatedInterest = BigDecimal.ZERO;
        this.status = "ACTIVE";
        this.maturityDate = LocalDate.now().plusDays(termDays);
        this.createdAt = LocalDateTime.now();
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public BigDecimal getInitialAmount() { return initialAmount; }
    public void setInitialAmount(BigDecimal initialAmount) { this.initialAmount = initialAmount; }

    public BigDecimal getAnnualRate() { return annualRate; }
    public void setAnnualRate(BigDecimal annualRate) { this.annualRate = annualRate; }

    public int getTermDays() { return termDays; }
    public void setTermDays(int termDays) { this.termDays = termDays; }

    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }

    public BigDecimal getAccumulatedInterest() { return accumulatedInterest; }
    public void setAccumulatedInterest(BigDecimal accumulatedInterest) {
        this.accumulatedInterest = accumulatedInterest;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
