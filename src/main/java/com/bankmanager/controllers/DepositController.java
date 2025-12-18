package com.bankmanager.controllers;

import com.bankmanager.models.Deposit;
import com.bankmanager.services.DepositService;
import com.bankmanager.utils.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DepositController {
    private DepositService depositService = new DepositService();
    private ObjectMapper mapper = new ObjectMapper();
    private List<Deposit> deposits = new ArrayList<>(); // Mock storage
    
    public String create(Map<String, Object> data, String token, HttpExchange exchange) {
        try {
            int userId = ((Number) data.get("userId")).intValue();
            int accountId = ((Number) data.get("accountId")).intValue();
            BigDecimal amount = BigDecimal.valueOf(((Number) data.get("amount")).doubleValue());
            BigDecimal annualRate = BigDecimal.valueOf(((Number) data.get("annualRate")).doubleValue());
            int termDays = ((Number) data.get("termDays")).intValue();
            
            Deposit deposit = depositService.createDeposit(userId, accountId, amount, annualRate, termDays);
            
            if (deposit == null) {
                return "{\"error\":\"Failed to create deposit\"}";
            }
            
            deposits.add(deposit);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Deposit created successfully");
            response.put("deposit", deposit);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка открытия депозита", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String getAll(String token, HttpExchange exchange) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("deposits", deposits);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка получения депозитов", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
