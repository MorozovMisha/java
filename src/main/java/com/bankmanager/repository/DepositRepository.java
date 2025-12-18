package com.bankmanager.repository;

import com.bankmanager.database.DatabaseManager;
import com.bankmanager.models.Deposit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepositRepository {
    private DatabaseManager dbManager = DatabaseManager.getInstance();
    
    public Deposit findById(int id) {
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM deposits WHERE id = ?")) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDeposit(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Deposit> findByUserId(int userId) {
        List<Deposit> deposits = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM deposits WHERE user_id = ?")) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                deposits.add(mapResultSetToDeposit(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deposits;
    }
    
    public void save(Deposit deposit) {
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO deposits (user_id, account_id, initial_amount, annual_rate, term_days, current_balance, accumulated_interest, status, maturity_date) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
             )) {
            
            stmt.setInt(1, deposit.getUserId());
            stmt.setInt(2, deposit.getAccountId());
            stmt.setBigDecimal(3, deposit.getInitialAmount());
            stmt.setBigDecimal(4, deposit.getAnnualRate());
            stmt.setInt(5, deposit.getTermDays());
            stmt.setBigDecimal(6, deposit.getCurrentBalance());
            stmt.setBigDecimal(7, deposit.getAccumulatedInterest());
            stmt.setString(8, deposit.getStatus());
            stmt.setDate(9, java.sql.Date.valueOf(deposit.getMaturityDate()));
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private Deposit mapResultSetToDeposit(ResultSet rs) throws SQLException {
        Deposit deposit = new Deposit();
        deposit.setId(rs.getInt("id"));
        deposit.setUserId(rs.getInt("user_id"));
        deposit.setAccountId(rs.getInt("account_id"));
        deposit.setInitialAmount(rs.getBigDecimal("initial_amount"));
        deposit.setAnnualRate(rs.getBigDecimal("annual_rate"));
        deposit.setTermDays(rs.getInt("term_days"));
        deposit.setCurrentBalance(rs.getBigDecimal("current_balance"));
        deposit.setAccumulatedInterest(rs.getBigDecimal("accumulated_interest"));
        deposit.setStatus(rs.getString("status"));
        deposit.setMaturityDate(rs.getDate("maturity_date").toLocalDate());
        
        return deposit;
    }
}
