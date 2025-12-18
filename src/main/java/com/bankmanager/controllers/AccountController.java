package com.bankmanager.controllers;

import com.bankmanager.models.Account;
import com.bankmanager.services.AccountService;
import com.bankmanager.utils.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountController {
    private AccountService accountService = new AccountService();
    private ObjectMapper mapper = new ObjectMapper();
    private List<Account> accounts = new ArrayList<>(); // Mock storage
    
    public String create(Map<String, Object> data, String token, HttpExchange exchange) {
        try {
            int userId = ((Number) data.get("userId")).intValue();
            String accountType = (String) data.get("accountType");
            String currency = (String) data.get("currency");
            
            Account account = accountService.createAccount(userId, accountType, currency);
            
            if (account == null) {
                return "{\"error\":\"Failed to create account\"}";
            }
            
            accounts.add(account);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Account created successfully");
            response.put("account", account);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка создания счета", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String getAll(String token, HttpExchange exchange) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("accounts", accounts);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка получения счетов", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String getById(int id, String token, HttpExchange exchange) {
        try {
            Account account = accounts.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null);
            
            if (account == null) {
                return "{\"error\":\"Account not found\"}";
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("account", account);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка получения счета", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
