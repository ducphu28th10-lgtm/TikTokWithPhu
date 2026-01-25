package com.tiktoklive.withphu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class RandomCommand implements CommandExecutor {
    
    private final Plugin plugin;

    public RandomCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Chỉ cho phép Admin hoặc OP dùng lệnh này
        if (!sender.hasPermission("tiktok.admin")) {
            sender.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
            return true;
        }

        String triggerName = sender.getName(); // Lấy tên người gõ lệnh làm tên "người tặng" giả
        
        GiftHandler giftHandler = new GiftHandler(plugin);
        
        sender.sendMessage("§a[Random] Đang chọn ngẫu nhiên một quà...");
        giftHandler.triggerRandomGift(triggerName);

        return true;
    }
}