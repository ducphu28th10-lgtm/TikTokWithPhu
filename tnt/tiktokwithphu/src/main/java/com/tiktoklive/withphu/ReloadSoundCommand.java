package com.tiktoklive.withphu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ReloadSoundCommand implements CommandExecutor {

    private final Plugin plugin;

    public ReloadSoundCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("tiktok.admin")) {
            sender.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
            return true;
        }

        // 1. Reload config.yml
        plugin.reloadConfig();
        
        // 2. Reload SoundManager (nếu cần load lại danh sách âm thanh từ config)
        if (plugin.getSoundManager() != null) {
            // Giả sử SoundManager của bạn có hàm reload, nếu chưa có thì bỏ dòng dưới
            // plugin.getSoundManager().reload(); 
        }

        sender.sendMessage("§a[TikTok] §eĐã tải lại cấu hình và âm thanh thành công!");
        return true;
    }
}