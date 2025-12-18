package com.bankmanager.services;

import com.bankmanager.models.User;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Сервис аутентификации
 */
public class AuthService {
    
    /**
     * Хеширование пароля
     */
    public String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка при хешировании пароля", e);
        }
    }

    /**
     * Проверка пароля
     */
    public boolean verifyPassword(String password, String hash) {
        return hashPassword(password).equals(hash);
    }

    /**
     * Регистрация пользователя
     */
    public User registerUser(String username, String email, String password, String fullName) {
        // Проверка валидности данных
        if (username == null || username.length() < 3) {
            throw new IllegalArgumentException("Имя пользователя должно быть минимум 3 символа");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Некорректный email");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Пароль должен быть минимум 8 символов");
        }

        User user = new User(username, email, fullName);
        user.setPasswordHash(hashPassword(password));
        
        return user;
    }

    /**
     * Проверка учетных данных для входа
     */
    public boolean validateCredentials(User user, String password) {
        if (user == null) {
            return false;
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("Аккаунт заблокирован");
        }
        return verifyPassword(password, user.getPasswordHash());
    }
}