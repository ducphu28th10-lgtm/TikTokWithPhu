package com.tiktoklive.withphu;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class WebOverlay {
    private static HttpServer server;
    private static int winCount = 0; // Biến lưu số trận thắng
    private static final int TARGET_WIN = 10;
    private static final int PORT = 2510; 
    private static JavaPlugin plugin;

    public static void start(JavaPlugin instance) {
        plugin = instance;
        try {
            server = HttpServer.create(new InetSocketAddress(PORT), 0);
            
            // Trang chủ hiển thị giao diện
            server.createContext("/", new OverlayHandler());
            
            // API lấy dữ liệu
            server.createContext("/api/data", new DataHandler());
            
            server.setExecutor(null);
            server.start();
            plugin.getLogger().info("Web Overlay da chay tai: http://localhost:" + PORT);
            
            createDefaultHtml();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // Hàm gọi từ bên ngoài để cộng trừ điểm
    public static void addWin(int amount) {
        winCount += amount;
    }

    private static void createDefaultHtml() {
        Path path = Paths.get(plugin.getDataFolder().getAbsolutePath(), "overlay.html");
        if (!Files.exists(path)) {
            try {
                plugin.saveResource("overlay.html", false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    static class OverlayHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            Path path = Paths.get(plugin.getDataFolder().getAbsolutePath(), "overlay.html");
            String response = "";
            if (Files.exists(path)) {
                response = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            } else {
                response = "<h1>File overlay.html not found!</h1>";
            }
            t.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            t.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
            OutputStream os = t.getResponseBody();
            os.write(response.getBytes(StandardCharsets.UTF_8));
            os.close();
        }
    }

    static class DataHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String json = "{\"wins\": " + winCount + ", \"target\": " + TARGET_WIN + "}";
            t.getResponseHeaders().set("Content-Type", "application/json");
            t.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            t.sendResponseHeaders(200, json.length());
            OutputStream os = t.getResponseBody();
            os.write(json.getBytes());
            os.close();
        }
    }
}