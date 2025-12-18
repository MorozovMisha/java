package com.bankmanager.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LoanPayment {
    private int id;
    private int loanId;
    private LocalDate paymentDate;
    private BigDecimal principal;
    private BigDecimal interest;
    private BigDecimal totalPayment;
    private String status;

    // Constructors
    public LoanPayment() {}

    public LoanPayment(int loanId, LocalDate paymentDate, BigDecimal principal,
                       BigDecimal interest, BigDecimal totalPayment) {
        this.loanId = loanId;
        this.paymentDate = paymentDate;
        this.principal = principal;
        this.interest = interest;
        this.totalPayment = totalPayment;
        this.status = "PENDING";
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLoanId() { return loanId; }
    public void setLoanId(int loanId) { this.loanId = loanId; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public BigDecimal getPrincipal() { return principal; }
    public void setPrincipal(BigDecimal principal) { this.principal = principal; }

    public BigDecimal getInterest() { return interest; }
    public void setInterest(BigDecimal interest) { this.interest = interest; }

    public BigDecimal getTotalPayment() { return totalPayment; }
    public void setTotalPayment(BigDecimal totalPayment) { this.totalPayment = totalPayment; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
