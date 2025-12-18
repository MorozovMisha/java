package com.bankmanager.controllers;

import com.bankmanager.models.User;
import com.bankmanager.services.AuthService;
import com.bankmanager.security.JwtUtil;
import com.bankmanager.utils.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import java.util.HashMap;
import java.util.Map;

public class AuthController {
    private AuthService authService = new AuthService();
    private ObjectMapper mapper = new ObjectMapper();
    
    public String login(Map<String, Object> data, HttpExchange exchange) {
        try {
            String username = (String) data.get("username");
            String password = (String) data.get("password");
            
            if (username == null || password == null) {
                return "{\"error\":\"Username and password required\"}";
            }
            
            // Здесь нужно получить пользователя из БД
            // Для примера создаем фиктивного пользователя
            User user = new User();
            user.setId(1);
            user.setUsername(username);
            user.setPasswordHash(authService.hashPassword(password));
            user.setRole("USER");
            
            // Проверяем пароль
            if (!authService.validateCredentials(user, password)) {
                return "{\"error\":\"Invalid credentials\"}";
            }
            
            String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", user);
            
            Logger.info("✅ Пользователь " + username + " вошел в систему");
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка входа", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String register(Map<String, Object> data, HttpExchange exchange) {
        try {
            String username = (String) data.get("username");
            String email = (String) data.get("email");
            String password = (String) data.get("password");
            String fullName = (String) data.get("fullName");
            
            User user = authService.registerUser(username, email, password, fullName);
            
            if (user == null) {
                return "{\"error\":\"Registration failed\"}";
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("user", user);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка регистрации", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
    
    public String verify(String token, HttpExchange exchange) {
        try {
            if (token == null || token.isEmpty()) {
                return "{\"error\":\"Token required\"}";
            }
            
            boolean valid = JwtUtil.validateToken(token);
            
            if (!valid) {
                return "{\"error\":\"Invalid token\"}";
            }
            
            Map<String, String> info = JwtUtil.getTokenInfo(token);
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", true);
            response.put("info", info);
            
            return mapper.writeValueAsString(response);
            
        } catch (Exception e) {
            Logger.error("Ошибка верификации токена", e);
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
