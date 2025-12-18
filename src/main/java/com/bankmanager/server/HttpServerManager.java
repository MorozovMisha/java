package com.bankmanager.server;

import com.bankmanager.utils.Logger;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.net.InetSocketAddress;

public class HttpServerManager {
    private HttpServer server;
    private int port;
    
    public HttpServerManager(int port) {
        this.port = port;
    }
    
    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
            
            // API endpoints
            server.createContext("/api/auth", new RequestHandler("/api/auth"));
            server.createContext("/api/accounts", new RequestHandler("/api/accounts"));
            server.createContext("/api/loans", new RequestHandler("/api/loans"));
            server.createContext("/api/deposits", new RequestHandler("/api/deposits"));
            server.createContext("/api/payments", new RequestHandler("/api/payments"));
            server.createContext("/api/admin", new RequestHandler("/api/admin"));
            server.createContext("/api/health", exchange -> {
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().write("{\"status\":\"OK\"}".getBytes());
                exchange.close();
            });
            
            // Static content
            server.createContext("/", new StaticFileHandler("frontend"));
            
            // CORS filter
            server.setExecutor(null);
            
            server.start();
            Logger.info("🌐 HTTP сервер запущен на порту " + port);
            
        } catch (IOException e) {
            Logger.error("Ошибка запуска HTTP сервера", e);
        }
    }
    
    public void stop() {
        if (server != null) {
            server.stop(0);
            Logger.info("🛑 HTTP сервер остановлен");
        }
    }
}
