package com.bankmanager.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Утилита для работы с JWT токенами
 */
public class JwtUtil {
    private static final String SECRET_KEY = "BankManagerPro_SuperSecretKey_2025_ChangeInProduction";
    private static final long EXPIRATION_TIME = 3600000; // 1 час в миллисекундах

    /**
     * Генерирование JWT токена
     */
    public static String generateToken(int userId, String username, String role) {
        long issuedAt = System.currentTimeMillis();
        long expiresAt = issuedAt + EXPIRATION_TIME;

        // Header
        String header = Base64.getEncoder().encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());

        // Payload
        String payload = Base64.getEncoder().encodeToString(
            ("{\"user_id\":" + userId + ",\"username\":\"" + username + "\",\"role\":\"" + role + 
              "\",\"iat\":" + issuedAt + ",\"exp\":" + expiresAt + "}").getBytes()
        );

        // Signature
        String signature = generateSignature(header + "." + payload);

        return header + "." + payload + "." + signature;
    }

    /**
     * Проверка корректности JWT токена
     */
    public static boolean validateToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return false;
            }

            String header = parts[0];
            String payload = parts[1];
            String signature = parts[2];

            // Проверка подписи
            String expectedSignature = generateSignature(header + "." + payload);
            if (!expectedSignature.equals(signature)) {
                return false;
            }

            // Проверка expiration
            String decodedPayload = new String(Base64.getDecoder().decode(payload));
            long expiresAt = Long.parseLong(extractField(decodedPayload, "exp"));
            
            return System.currentTimeMillis() < expiresAt;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Извлечение информации из токена
     */
    public static Map<String, String> getTokenInfo(String token) {
        try {
            String[] parts = token.split("\\.");
            String decodedPayload = new String(Base64.getDecoder().decode(parts[1]));

            Map<String, String> info = new HashMap<>();
            info.put("user_id", extractField(decodedPayload, "user_id"));
            info.put("username", extractField(decodedPayload, "username"));
            info.put("role", extractField(decodedPayload, "role"));
            
            return info;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Генерирование подписи
     */
    private static String generateSignature(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((data + SECRET_KEY).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при генерировании подписи", e);
        }
    }

    /**
     * Извлечение значения поля из JSON строки
     */
    private static String extractField(String json, String fieldName) {
        String search = "\"" + fieldName + "\":";
        int startIndex = json.indexOf(search);
        if (startIndex == -1) {
            return null;
        }

        startIndex += search.length();
        int endIndex = json.indexOf(",", startIndex);
        if (endIndex == -1) {
            endIndex = json.indexOf("}", startIndex);
        }

        String value = json.substring(startIndex, endIndex).trim();
        if (value.startsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }

        return value;
    }
}