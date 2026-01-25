package com.tiktoklive.withphu;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SoundManager {
    private final Map<UUID, Integer> lastYBlock = new HashMap<>();

    public SoundManager(Plugin plugin) {
    }

    public void handlePlayerMove(Player player) {
        UUID playerId = player.getUniqueId();
        int currentY = (int) Math.floor(player.getLocation().getY());

        // --- ĐOẠN CODE HIỆN ACTIONBAR ---
        // Nội dung hiển thị: §e (Vàng), §l (Đậm), §f (Trắng)
        String message = "§e§lTọa độ Y hiện tại: §f" + currentY;
        
        // Gửi tin nhắn tới vị trí ACTION_BAR
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(message));
        // -------------------------------

        Integer previousY = lastYBlock.get(playerId);
        if (previousY == null) {
            previousY = currentY;
        }

        if (Math.abs(currentY - previousY) == 1) {
            player.playSound(player.getLocation(), "tiktok.jump_sound", 0.5f, 1.5f);
        }
        
        lastYBlock.put(playerId, currentY);
    }

    // Đừng quên hàm này để giải phóng bộ nhớ đã thảo luận trước đó
    public void removePlayer(UUID playerUUID) {
        lastYBlock.remove(playerUUID);
    }
}