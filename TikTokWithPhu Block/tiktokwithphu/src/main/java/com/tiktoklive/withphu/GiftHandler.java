package com.tiktoklive.withphu;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class GiftHandler {

    private final Plugin plugin;
    private static final List<GiftData> giftList = new ArrayList<>();
    private final Random random = new Random();
    
    private static String currentSound = null; 

    private static final List<String> PROTECTED_SOUNDS = Arrays.asList(
        "tiktok.sevensecond_sound",
        "tiktok.threesecond_sound",
        "tiktok.win_sound"
    );

    static {
        // --- QUÀ CAGE (NHÀ TÙ) ---
        giftList.add(new GiftData("8913", "Rosa", "tiktok.rosa_sound", "phu_infblock cage 5"));
        // --- QUÀ GIẢM ÁN (LUCKY PIG) ---
        giftList.add(new GiftData("7375", "Lucky Pig", "tiktok.luckypig_sound", "phu_infblock cage -5"));
        
        // --- CÁC QUÀ KHÁC ---
        giftList.add(new GiftData("5655", "Rose", "tiktok.rose_sound", "phu_infblock + 10"));
        giftList.add(new GiftData("5269", "TikTok", "tiktok.tiktok_sound", "phu_infblock - 10"));
        giftList.add(new GiftData("7934", "Heart Me", "tiktok.heartme_sound", "phu_infblock fast 10"));
        giftList.add(new GiftData("5659", "Paper Crane", "tiktok.papercrane_sound", "phu_infblock fast 60"));
        giftList.add(new GiftData("5658", "Perfume", "tiktok.perfume_sound", "phu_infblock - 200"));
        giftList.add(new GiftData("5879", "Doughnut", "tiktok.doughnut_sound", "phu_infblock + 300"));
        giftList.add(new GiftData("6427", "Hat and Mustache", "tiktok.hatandmustache_sound", "phu_infblock - 1000"));
        giftList.add(new GiftData("5739", "Money Gun", "tiktok.moneygun_sound", "phu_infblock - 5000"));
        giftList.add(new GiftData("11046", "Galaxy", "tiktok.galaxy_sound", "phu_infblock + 10000"));
        giftList.add(new GiftData("5765", "Motorcycle", "tiktok.motorcycle_sound", "phu_infblock + 50000"));
    }

    public GiftHandler(Plugin plugin) {
        this.plugin = plugin;
    }

    public void handleGift(String giftId, String nickname) {
        String cleanedName = cleanNickname(nickname);

        if (giftId.equals("5585")) {
            triggerRandomGift(cleanedName);
            return;
        }

        for (GiftData gift : giftList) {
            if (gift.id.equals(giftId)) {
                executeGift(gift, cleanedName);
                return;
            }
        }
    }

    public void triggerRandomGift(String triggerUser) {
        if (giftList.isEmpty()) return;
        GiftData randomGift = giftList.get(random.nextInt(giftList.size()));
        executeGift(randomGift, triggerUser);
    }

    private void executeGift(GiftData gift, String nickname) {
        String finalCommand = gift.command.replace("%user%", nickname);

        Bukkit.getScheduler().runTask(plugin, () -> {
            
            if (currentSound != null) {
                if (!PROTECTED_SOUNDS.contains(currentSound)) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.stopSound(currentSound);
                    }
                }
            }

            if (gift.sound != null) {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.playSound(p.getLocation(), gift.sound, 1.0f, 1.0f);
                }
                currentSound = gift.sound; 
            }

            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand);

            String title = "";
            String subtitle = "";

            if (gift.id.equals("11046")) title = "§c-1 WIN";
            else if (gift.id.equals("5765")) title = "§c-5 WIN";

            String[] parts = gift.command.split(" ");
            if (parts.length >= 3) {
                String action = parts[1]; 
                String value = parts[2]; 

                switch (action) {
                    case "+": subtitle = "§e" + nickname + " §fđã gửi §a+" + value; break;
                    case "-": subtitle = "§e" + nickname + " §fđã gửi §c-" + value; break;
                    case "fast": subtitle = "§e" + nickname + " §fđã tăng tốc trong §b" + value + "s"; break;
                    case "cage": 
                        // Kiểm tra nếu giá trị là âm (Lucky Pig)
                        if (value.startsWith("-")) {
                            subtitle = "§a§l" + nickname + " §eđã GIẢM ÁN TÙ cho bạn!";
                        } else {
                            subtitle = "§c§l" + nickname + " §eđã NHỐT bạn!";
                        }
                        break;
                    default: subtitle = "§e" + nickname + " §fđã gửi §d" + gift.name; break;
                }
            } else {
                subtitle = "§e" + nickname + " §fđã gửi §d" + gift.name;
            }

            for (Player p : Bukkit.getOnlinePlayers()) {
                p.sendTitle(title, subtitle, 0, 60, 10);
            }

            String msg = "§d§l[TikTok] §e" + nickname + " §fđã tặng §b" + gift.name;
            Bukkit.broadcastMessage(msg);
        });
    }

    private String cleanNickname(String nickname) {
        if (nickname == null) return "Unknown";
        return nickname.startsWith("@") ? nickname.substring(1) : nickname;
    }

    private static class GiftData {
        String id;
        String name;
        String sound;
        String command;

        public GiftData(String id, String name, String sound, String command) {
            this.id = id;
            this.name = name;
            this.sound = sound;
            this.command = command;
        }
    }
}