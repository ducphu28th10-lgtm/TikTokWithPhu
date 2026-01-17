package com.tiktoklive.withphu;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class GiftHandler {

    private final Plugin plugin;

    public GiftHandler(Plugin plugin) {
        this.plugin = plugin;
    }

    public void handleGift(String giftId, String nickname) {
        // === 1. XÁC ĐỊNH THÔNG TIN QUÀ ===
        String tempGiftName = null;
        String tempSoundKey = null;
        String tempCommand = null;

        // Làm sạch nickname ngay từ đầu
        String cleanedName = cleanNickname(nickname);

        switch (giftId) {
            case "7168": // Money Gun
                tempGiftName = "Money Gun";
                tempSoundKey = "tiktok.moneygun_sound";
                tempCommand = "sandbox tnt 1000";
                break;
            case "5660": // Hand Hearts
                tempGiftName = "Hand Hearts";
                tempSoundKey = "tiktok.handhearts_sound";
                tempCommand = "sandbox randomrow 30";
                break;
            case "5658": // Perfume
                tempGiftName = "Perfume";
                tempSoundKey = "tiktok.perfume_sound";
                tempCommand = "sandbox sand random 400";
                break;
            case "7934": // Heart Me
                tempGiftName = "Heart Me";
                tempSoundKey = "tiktok.heartme_sound";
                tempCommand = "sandbox sand random 400";
                break;
            case "5655": // Rose
                tempGiftName = "Rose";
                tempSoundKey = "tiktok.rose_sound";
                tempCommand = "sandbox sand red 50";
                break;
            case "7264": // Mishka Bear
                tempGiftName = "Mishka Bear";
                tempSoundKey = "tiktok.mishkabear_sound";
                tempCommand = "rain2 TikTokWithPhu " + cleanedName;
                break;
            case "5879": // Doughnut
                tempGiftName = "Doughnut";
                tempSoundKey = "tiktok.doughnut_sound";
                tempCommand = "rain TikTokWithPhu " + cleanedName;
                break;
            case "5269": // TikTok
                tempGiftName = "TikTok";
                tempSoundKey = "tiktok.tiktok_sound";
                tempCommand = "sandbox tnt 3";
                break;
            case "9468": // Rhythmic
                tempGiftName = "Rhythmic Bear";
                tempSoundKey = "tiktok.rhythmic_sound";
                tempCommand = "sandbox randomrow 100";
                break;
            case "5509": // Sunglasses
                tempGiftName = "Sunglasses";
                tempSoundKey = "tiktok.sunglasses_sound";
                tempCommand = "sandbox sandrow yellow 40";
                break;
        }

        // === 2. THỰC THI NẾU CÓ DỮ LIỆU HỢP LỆ ===
        if (tempCommand != null) {
            // FIX TOÀN BỘ LỖI: Chuyển tất cả thành final để lambda có thể đọc được
            final String finalSoundKey = tempSoundKey;
            final String finalCommand = tempCommand;
            final String finalGiftName = tempGiftName;
            final String finalNickname = cleanedName; // Quan trọng: Thêm biến này

            Bukkit.getScheduler().runTask(plugin, () -> {
                // 1. Phát âm thanh
                if (finalSoundKey != null) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.playSound(p.getLocation(), finalSoundKey, 1.0f, 1.0f);
                    }
                }

                // 2. Chạy lệnh Console
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand);

                // 3. Gửi thông báo
                if (finalGiftName != null) {
                    String msg = "§d§l[TikTok] §e" + finalNickname + " §fđã tặng §b" + finalGiftName + "§f!";
                    
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        player.sendMessage(msg);
                    }
                    Bukkit.getLogger().info(msg);
                }
            });
        }
    }

    private String cleanNickname(String nickname) {
        if (nickname == null) return "Unknown";
        return nickname.startsWith("@") ? nickname.substring(1) : nickname;
    }
}