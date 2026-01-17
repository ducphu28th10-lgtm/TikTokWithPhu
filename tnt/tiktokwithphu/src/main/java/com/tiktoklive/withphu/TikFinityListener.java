package com.tiktoklive.withphu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.concurrent.ConcurrentHashMap;

public class TikFinityListener {
    private final Plugin plugin;
    private final GiftHandler giftHandler;
    private WebSocketClient client;
    private final ConcurrentHashMap<String, Integer> lastMilestones = new ConcurrentHashMap<>();
    private static final int LIKE_STEP = 100;

    public TikFinityListener(Plugin plugin) {
        this.plugin = plugin;
        this.giftHandler = new GiftHandler(plugin);
    }

    public void connect() {
        if (!plugin.isLicenseValid()) return;
        try {
            client = new WebSocketClient(new URI("ws://localhost:21213/")) {
                @Override
                public void onOpen(ServerHandshake handshake) {
                    plugin.getLogger().info("✅ Connected to TikFinity");
                }

                @Override
                public void onMessage(String message) {
                    try {
                        JsonObject root = JsonParser.parseString(message).getAsJsonObject();
                        String event = "";
                        if (root.has("event")) {
                            event = root.get("event").getAsString();
                        }
                        JsonObject data = new JsonObject();
                        if (root.has("data")) {
                            data = root.getAsJsonObject("data");
                        }

                        if ("follow".equals(event)) {
                            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                                @Override
                                public void run() {
                                    for (org.bukkit.entity.Player p : Bukkit.getOnlinePlayers()) {
                                        p.playSound(p.getLocation(), "tiktok.follow_sound", 1.0f, 1.0f);
                                    }
                                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "sandbox sandrow lime 5");
                                }
                            });
                        } else if ("like".equals(event) && data.has("totalLikeCount")) {
                            String username = data.get("uniqueId").getAsString();
                            int totalLikes = data.get("totalLikeCount").getAsInt();
                            handleLikeMilestone(username, totalLikes);
                        } else if ("gift".equals(event)) {
                            String giftId = "";
                            if (data.has("giftId")) {
                                giftId = data.get("giftId").getAsString();
                            }
                            String nickname = "anonymous";
                            if (data.has("uniqueId")) {
                                nickname = data.get("uniqueId").getAsString();
                            }
                            giftHandler.handleGift(giftId, nickname);
                        }
                    } catch (Exception e) {
                        plugin.getLogger().warning("Failed to parse: " + message);
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    plugin.getLogger().warning("TikFinity disconnected: " + reason);
                }

                @Override
                public void onError(Exception ex) {
                    plugin.getLogger().severe("WebSocket error: " + ex.getMessage());
                }
            };
            client.connect();
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to connect to TikFinity: " + e.getMessage());
        }
    }

    private void handleLikeMilestone(String username, int totalLikes) {
        if (!lastMilestones.containsKey(username)) {
            int initialMilestone = (totalLikes / LIKE_STEP) * LIKE_STEP;
            lastMilestones.put(username, initialMilestone);
            return;
        }

        int lastProcessed = lastMilestones.get(username);
        if (totalLikes >= lastProcessed + LIKE_STEP) {
            int timesToExecute = (totalLikes - lastProcessed) / LIKE_STEP;
            lastMilestones.put(username, lastProcessed + (timesToExecute * LIKE_STEP));

            Bukkit.getScheduler().runTask(plugin, new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < timesToExecute; i++) {
                        for (org.bukkit.entity.Player p : Bukkit.getOnlinePlayers()) {
                            p.playSound(p.getLocation(), "tiktok.like_sound", 1.0f, 1.0f);
                        }
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "sandbox tnt 1");
                    }
                }
            });
        }
    }

    public void disconnect() {
        if (client != null && client.isOpen()) {
            client.close();
        }
    }
}