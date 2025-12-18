package com.bankmanager.controllers;

import com.bankmanager.models.Transaction;
import com.bankmanager.services.PaymentService;
import com.bankmanager.utils.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentController {
    private PaymentService paymentService = new PaymentService();
    private ObjectMapper mapper = new ObjectMapper();
    private List<Transaction> transactions = new ArrayList<>(); // Mock storage
    
    public String transfer(Map<String, Object> data, String token, HttpExchange exchange) {
        try {
            int fromAccountId = ((Number) data.get("fromAccountId")).intValue();
            int toAccountId = ((Number) data.get("toAccountId")).intValue();
            BigDecimal amount = BigDecimal.valueOf(((Number) data.get("amount")).doubleValue());
            String description = (String) data.get("description");
            
            Transaction transaction = paymentService.performTransfer(
                fromAccountId, toAccountId, amount, description, "TRANSFER"
            );
            
            transactions.add(transaction);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Transfer completed");
            response.put("transaction", transaction);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка при переводе", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String getHistory(String token, HttpExchange exchange) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка получения истории", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
