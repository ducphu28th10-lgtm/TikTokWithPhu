package com.tiktoklive.withphu;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class LicenseChecker {
    private final JavaPlugin plugin;
    private static final String LICENSE_URL = "https://script.google.com/macros/s/AKfycby-lOmUdkLeLkK0J38Y77A2FNmTo6gdfvLKrNufkjrqBU2plDq-xRzcIL7afC0yyOXbZA/exec";
    private static final String CACHE_FILE_PATH = "plugins/TikTokWithPhu/license_cache.json";
    private final Gson gson = new Gson();

    public LicenseChecker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean checkLicense() {
        if (loadFromCache()) return true;
        String licenseKey = plugin.getConfig().getString("license.key", "").trim();
        if (licenseKey.isEmpty()) {
            saveInvalidCache();
            return false;
        }

        try {
            String encodedKey = URLEncoder.encode(licenseKey, StandardCharsets.UTF_8.name());
            String serverName = plugin.getServer().getName();
            String urlString = LICENSE_URL + "?key=" + encodedKey + "&server=" + serverName;

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);

            if (conn.getResponseCode() == 200) {
                Scanner scanner = new Scanner(conn.getInputStream(), "UTF-8");
                StringBuilder response = new StringBuilder();
                while (scanner.hasNext()) {
                    response.append(scanner.nextLine());
                }
                scanner.close();

                JsonObject json = gson.fromJson(response.toString(), JsonObject.class);
                boolean valid = json.get("valid").getAsBoolean();
                saveToCache(json);
                return valid;
            } else {
                saveInvalidCache();
                return false;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("⚠️ License check failed: " + e.getMessage());
            return loadFromCache();
        }
    }

    private boolean loadFromCache() {
        try {
            File cacheFile = new File(CACHE_FILE_PATH);
            if (!cacheFile.exists()) return false;
            Scanner scanner = new Scanner(cacheFile, "UTF-8");
            StringBuilder content = new StringBuilder();
            while (scanner.hasNext()) {
                content.append(scanner.nextLine());
            }
            scanner.close();

            JsonObject cacheData = gson.fromJson(content.toString(), JsonObject.class);
            long now = System.currentTimeMillis();
            boolean isValid = cacheData.get("valid").getAsBoolean();
            boolean isFresh = cacheData.get("last_check").getAsLong() + 86400000 > now;
            return isValid && isFresh;
        } catch (Exception e) {
            return false;
        }
    }

    private void saveToCache(JsonObject data) {
        try {
            JsonObject cacheData = new JsonObject();
            cacheData.addProperty("last_check", System.currentTimeMillis());
            cacheData.addProperty("valid", data.get("valid").getAsBoolean());
            
            File cacheFile = new File(CACHE_FILE_PATH);
            cacheFile.getParentFile().mkdirs();
            FileWriter writer = new FileWriter(cacheFile);
            writer.write(cacheData.toString());
            writer.close();
        } catch (Exception e) {
            plugin.getLogger().severe("Cache save failed: " + e.getMessage());
        }
    }

    private void saveInvalidCache() {
        JsonObject cacheData = new JsonObject();
        cacheData.addProperty("last_check", System.currentTimeMillis());
        cacheData.addProperty("valid", false);
        saveToCache(cacheData);
    }
}