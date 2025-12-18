package com.bankmanager.controllers;

import com.bankmanager.models.Loan;
import com.bankmanager.models.LoanPayment;
import com.bankmanager.services.LoanService;
import com.bankmanager.utils.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoanController {
    private LoanService loanService = new LoanService();
    private ObjectMapper mapper = new ObjectMapper();
    private List<Loan> loans = new ArrayList<>(); // Mock storage
    
    public String apply(Map<String, Object> data, String token, HttpExchange exchange) {
        try {
            int userId = ((Number) data.get("userId")).intValue();
            int accountId = ((Number) data.get("accountId")).intValue();
            BigDecimal amount = BigDecimal.valueOf(((Number) data.get("amount")).doubleValue());
            BigDecimal annualRate = BigDecimal.valueOf(((Number) data.get("annualRate")).doubleValue());
            int termMonths = ((Number) data.get("termMonths")).intValue();
            
            Loan loan = loanService.createLoanApplication(userId, accountId, amount, annualRate, termMonths);
            
            if (loan == null) {
                return "{\"error\":\"Failed to create loan application\"}";
            }
            
            loans.add(loan);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Loan application created");
            response.put("loan", loan);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка подачи заявки на кредит", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String getAll(String token, HttpExchange exchange) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("loans", loans);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка получения кредитов", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String getById(int id, String token, HttpExchange exchange) {
        try {
            Loan loan = loans.stream()
                .filter(l -> l.getId() == id)
                .findFirst()
                .orElse(null);
            
            if (loan == null) {
                return "{\"error\":\"Loan not found\"}";
            }
            
            List<LoanPayment> schedule = loanService.generatePaymentSchedule(loan);
            
            Map<String, Object> response = new HashMap<>();
            response.put("loan", loan);
            response.put("schedule", schedule);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка получения кредита", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
