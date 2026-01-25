package com.tiktoklive.withphu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;

public class PlayerAbilityListener implements Listener {

    // Hàm dùng chung để kích hoạt bay
    private void enableFlying(Player player) {
        // Chạy delay 2 tick để tránh bị các plugin khác ghi đè lúc mới vào
        org.bukkit.Bukkit.getScheduler().runTaskLater(org.bukkit.Bukkit.getPluginManager().getPlugin("tiktokwithphu"), () -> {
            player.setAllowFlight(true);
            player.setFlying(true);
        }, 2L);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        enableFlying(e.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        enableFlying(e.getPlayer());
    }

    @EventHandler
    public void onGameModeChange(PlayerGameModeChangeEvent e) {
        enableFlying(e.getPlayer());
    }

    // Ưu tiên cao nhất (HIGHEST) để chặn sát thương
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            EntityDamageEvent.DamageCause cause = event.getCause();
            if (cause == EntityDamageEvent.DamageCause.FALL || 
                cause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION || 
                cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
                
                event.setCancelled(true);
            }
        }
    }
}