package com.tiktoklive.withphu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class TestGiftCommand implements CommandExecutor {

    private final Plugin plugin;

    public TestGiftCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("tiktok.admin")) {
            sender.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage("§eSử dụng: /test <gift_id>");
            sender.sendMessage("§7Ví dụ: /test 5655");
            return true;
        }

        String giftId = args[0];
        String mockNickname = "Admin_Test";

        GiftHandler giftHandler = new GiftHandler(plugin);
        sender.sendMessage("§a[Debug] Đang giả lập quà ID: §e" + giftId);
        giftHandler.handleGift(giftId, mockNickname);

        return true;
    }
}