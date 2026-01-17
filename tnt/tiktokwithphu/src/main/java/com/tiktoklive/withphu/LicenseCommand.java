package com.tiktoklive.withphu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class LicenseCommand implements CommandExecutor {
    private final Plugin plugin;

    public LicenseCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cChỉ có thể dùng lệnh này trong game!");
            return true;
        }
        Player player = (Player) sender;
        if (!player.isOp()) {
            player.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
            return true;
        }
        if (args.length < 1) {
            player.sendMessage("§eSử dụng: /xacnhankey <license_key>");
            return true;
        }

        String licenseKey = args[0].trim();
        plugin.getConfig().set("license.key", licenseKey);
        plugin.saveConfig();

        new BukkitRunnable() {
            @Override
            public void run() {
                boolean isValid = plugin.getLicenseChecker().checkLicense();
                plugin.setLicenseValid(isValid);

                if (isValid) {
                    player.sendMessage("§a✅ License key hợp lệ! Plugin đã được kích hoạt.");
                    plugin.getTikFinityListener().connect();
                } else {
                    player.sendMessage("§c❌ License key không hợp lệ! Vui lòng kiểm tra lại.");
                }
            }
        }.runTaskAsynchronously(plugin);

        return true;
    }
}