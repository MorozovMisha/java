package com.bankmanager.repository;

import com.bankmanager.database.DatabaseManager;
import com.bankmanager.models.Loan;
import com.bankmanager.models.LoanPayment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanRepository {
    private DatabaseManager dbManager = DatabaseManager.getInstance();
    
    public Loan findById(int id) {
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM loans WHERE id = ?")) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToLoan(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Loan> findByUserId(int userId) {
        List<Loan> loans = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM loans WHERE user_id = ?")) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                loans.add(mapResultSetToLoan(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loans;
    }
    
    public void save(Loan loan) {
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO loans (user_id, account_id, amount, annual_rate, term_months, status, remaining_balance, monthly_payment) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
             )) {
            
            stmt.setInt(1, loan.getUserId());
            stmt.setInt(2, loan.getAccountId());
            stmt.setBigDecimal(3, loan.getAmount());
            stmt.setBigDecimal(4, loan.getAnnualRate());
            stmt.setInt(5, loan.getTermMonths());
            stmt.setString(6, loan.getStatus());
            stmt.setBigDecimal(7, loan.getRemainingBalance());
            stmt.setBigDecimal(8, loan.getMonthlyPayment());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void saveLoanPayments(List<LoanPayment> payments) {
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO loan_payments (loan_id, payment_date, principal, interest, total_payment, status) " +
                 "VALUES (?, ?, ?, ?, ?, ?)"
             )) {
            
            for (LoanPayment payment : payments) {
                stmt.setInt(1, payment.getLoanId());
                stmt.setDate(2, java.sql.Date.valueOf(payment.getPaymentDate()));
                stmt.setBigDecimal(3, payment.getPrincipal());
                stmt.setBigDecimal(4, payment.getInterest());
                stmt.setBigDecimal(5, payment.getTotalPayment());
                stmt.setString(6, payment.getStatus());
                
                stmt.addBatch();
            }
            
            stmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private Loan mapResultSetToLoan(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setUserId(rs.getInt("user_id"));
        loan.setAccountId(rs.getInt("account_id"));
        loan.setAmount(rs.getBigDecimal("amount"));
        loan.setAnnualRate(rs.getBigDecimal("annual_rate"));
        loan.setTermMonths(rs.getInt("term_months"));
        loan.setStatus(rs.getString("status"));
        loan.setRemainingBalance(rs.getBigDecimal("remaining_balance"));
        loan.setMonthlyPayment(rs.getBigDecimal("monthly_payment"));
        
        return loan;
    }
}
