package com.bankmanager.controllers;

import com.bankmanager.utils.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import java.util.HashMap;
import java.util.Map;

public class AdminController {
    private ObjectMapper mapper = new ObjectMapper();
    
    public String handle(String path, String method, Map<String, Object> data, 
                        String token, HttpExchange exchange) {
        try {
            if (path.endsWith("/health")) {
                return getHealth();
            } else if (path.endsWith("/stats")) {
                return getStats();
            } else if (path.contains("/users")) {
                if ("GET".equals(method)) {
                    return getUsers();
                } else if ("PUT".equals(method)) {
                    return updateUser(data);
                }
            }
            
            return "{\"error\":\"Not found\"}";
            
        } catch (Exception e) {
            Logger.error("Ошибка в админ контроллере", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    private String getHealth() throws Exception {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("timestamp", System.currentTimeMillis());
        response.put("uptime", Runtime.getRuntime().totalMemory());
        
        return mapper.writeValueAsString(response);
    }
    
    private String getStats() throws Exception {
        Map<String, Object> response = new HashMap<>();
        response.put("totalUsers", 3);
        response.put("totalAccounts", 5);
        response.put("totalLoans", 2);
        response.put("totalDeposits", 1);
        response.put("totalTransactions", 10);
        
        return mapper.writeValueAsString(response);
    }
    
    private String getUsers() throws Exception {
        Map<String, Object> response = new HashMap<>();
        response.put("users", new Object[]{});
        
        return mapper.writeValueAsString(response);
    }
    
    private String updateUser(Map<String, Object> data) throws Exception {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User updated");
        response.put("user", data);
        
        return mapper.writeValueAsString(response);
    }
}
