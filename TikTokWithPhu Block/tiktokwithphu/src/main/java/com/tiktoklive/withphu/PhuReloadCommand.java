package com.tiktoklive.withphu;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class PhuReloadCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("tiktok.admin")) {
            sender.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
            return true;
        }

        // Thực thi lệnh kill armor stand qua console để đảm bảo quyền hạn
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "kill @e[type=minecraft:armor_stand]");
        
        sender.sendMessage("§a[PhuReload] §eĐã xóa toàn bộ ArmorStand (Hologram)!");
        return true;
    }
}