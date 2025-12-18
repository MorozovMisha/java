package com.bankmanager.server;

import com.bankmanager.controllers.*;
import com.bankmanager.utils.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class RequestHandler implements HttpHandler {
    private String context;
    private ObjectMapper mapper = new ObjectMapper();
    
    private AuthController authController;
    private AccountController accountController;
    private LoanController loanController;
    private DepositController depositController;
    private PaymentController paymentController;
    private AdminController adminController;
    
    public RequestHandler(String context) {
        this.context = context;
        this.authController = new AuthController();
        this.accountController = new AccountController();
        this.loanController = new LoanController();
        this.depositController = new DepositController();
        this.paymentController = new PaymentController();
        this.adminController = new AdminController();
    }
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        
        // CORS headers
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,Authorization");
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        
        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        
        try {
            String response = "";
            int statusCode = 404;
            
            // Parse request body
            String body = readRequestBody(exchange);
            Map<String, Object> data = new HashMap<>();
            
            if (!body.isEmpty()) {
                data = mapper.readValue(body, Map.class);
            }
            
            // Extract token if present
            String token = exchange.getRequestHeaders().getFirst("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            // Route requests
            if (path.startsWith("/api/auth")) {
                if ("POST".equals(method) && path.endsWith("/login")) {
                    response = authController.login(data, exchange);
                    statusCode = 200;
                } else if ("POST".equals(method) && path.endsWith("/register")) {
                    response = authController.register(data, exchange);
                    statusCode = 201;
                } else if ("GET".equals(method) && path.endsWith("/verify")) {
                    response = authController.verify(token, exchange);
                    statusCode = 200;
                }
            } 
            else if (path.startsWith("/api/accounts")) {
                if ("POST".equals(method) && path.equals("/api/accounts")) {
                    response = accountController.create(data, token, exchange);
                    statusCode = 201;
                } else if ("GET".equals(method) && path.equals("/api/accounts")) {
                    response = accountController.getAll(token, exchange);
                    statusCode = 200;
                } else if ("GET".equals(method)) {
                    int id = extractId(path);
                    response = accountController.getById(id, token, exchange);
                    statusCode = 200;
                }
            }
            else if (path.startsWith("/api/loans")) {
                if ("POST".equals(method) && path.endsWith("/apply")) {
                    response = loanController.apply(data, token, exchange);
                    statusCode = 201;
                } else if ("GET".equals(method) && path.equals("/api/loans")) {
                    response = loanController.getAll(token, exchange);
                    statusCode = 200;
                } else if ("GET".equals(method)) {
                    int id = extractId(path);
                    response = loanController.getById(id, token, exchange);
                    statusCode = 200;
                }
            }
            else if (path.startsWith("/api/deposits")) {
                if ("POST".equals(method) && path.equals("/api/deposits")) {
                    response = depositController.create(data, token, exchange);
                    statusCode = 201;
                } else if ("GET".equals(method)) {
                    response = depositController.getAll(token, exchange);
                    statusCode = 200;
                }
            }
            else if (path.startsWith("/api/payments")) {
                if ("POST".equals(method) && path.endsWith("/transfer")) {
                    response = paymentController.transfer(data, token, exchange);
                    statusCode = 200;
                } else if ("GET".equals(method)) {
                    response = paymentController.getHistory(token, exchange);
                    statusCode = 200;
                }
            }
            else if (path.startsWith("/api/admin")) {
                response = adminController.handle(path, method, data, token, exchange);
                statusCode = 200;
            }
            
            if (response.isEmpty()) {
                response = "{\"error\":\"Not found\"}";
                statusCode = 404;
            }
            
            exchange.sendResponseHeaders(statusCode, response.length());
            exchange.getResponseBody().write(response.getBytes());
            
        } catch (Exception e) {
            Logger.error("Ошибка обработки запроса", e);
            String error = "{\"error\":\"" + e.getMessage() + "\"}";
            exchange.sendResponseHeaders(500, error.length());
            exchange.getResponseBody().write(error.getBytes());
        } finally {
            exchange.close();
        }
    }
    
    private String readRequestBody(HttpExchange exchange) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody()));
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }
        return body.toString();
    }
    
    private int extractId(String path) {
        String[] parts = path.split("/");
        try {
            return Integer.parseInt(parts[parts.length - 1]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

class StaticFileHandler implements HttpHandler {
    private String basePath;
    
    public StaticFileHandler(String basePath) {
        this.basePath = basePath;
    }
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        
        File file = new File(basePath + path);
        
        if (file.exists() && !file.isDirectory()) {
            String contentType = getContentType(file.getName());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());
            
            FileInputStream fis = new FileInputStream(file);
            exchange.getResponseBody().write(fis.readAllBytes());
            fis.close();
        } else {
            String response = "File not found";
            exchange.sendResponseHeaders(404, response.length());
            exchange.getResponseBody().write(response.getBytes());
        }
        exchange.close();
    }
    
    private String getContentType(String filename) {
        if (filename.endsWith(".html")) return "text/html";
        if (filename.endsWith(".css")) return "text/css";
        if (filename.endsWith(".js")) return "application/javascript";
        if (filename.endsWith(".json")) return "application/json";
        return "text/plain";
    }
}
