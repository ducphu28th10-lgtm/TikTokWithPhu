package com.tiktoklive.withphu;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Random;

public class InfBlockManager {
    private final Plugin plugin;
    private Location blockLocation;
    private ArmorStand hologram;
    
    private int maxHealth = 208;
    private int currentHealth = 208;
    
    private static final int SPEED_1 = 10;
    private static final int SPEED_2 = 50;
    private static final int SPEED_3 = 200;
    
    private int healingQueue = 0;
    private BukkitTask healingTask;
    private BukkitTask winTask;
    private int countdown = 10;
    private boolean isWinningState = false;
    private final Random random = new Random();

    public InfBlockManager(Plugin plugin) {
        this.plugin = plugin;
    }

    public void createBlock(Player player) {
        removeBlock(); 
        Location rawLoc = player.getLocation().clone().subtract(0, 1, 0);
        Block block = rawLoc.getBlock();
        blockLocation = block.getLocation(); 
        block.setType(Material.OBSIDIAN); 
        createHologram();
        resetGame();
        
        player.sendMessage("§a[InfBlockWithPhu] §fĐã tạo khối thành công ngay dưới chân bạn!");
    }

    private void createHologram() {
        if (blockLocation == null) return;
        Location holoLoc = blockLocation.clone().add(0.5, 1.5, 0.5);
        hologram = (ArmorStand) blockLocation.getWorld().spawnEntity(holoLoc, EntityType.ARMOR_STAND);
        hologram.setVisible(false);
        hologram.setGravity(false);
        hologram.setCustomNameVisible(true);
        hologram.setMarker(true);
        updateHologram();
    }

    public void removeBlock() {
        if (hologram != null && !hologram.isDead()) {
            hologram.remove();
        }
        if (blockLocation != null) {
            blockLocation.getBlock().setType(Material.AIR);
        }
        stopWinTask();
        if (healingTask != null && !healingTask.isCancelled()) {
            healingTask.cancel();
        }
        blockLocation = null;
    }

    public void updateHealth(int amount) {
        if (blockLocation == null) return;

        if (amount > 0) {
            healingQueue += amount;
            blockLocation.getWorld().playSound(blockLocation, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 2.0f);
            blockLocation.getWorld().spawnParticle(Particle.HEART, blockLocation.clone().add(0.5, 1.5, 0.5), 10, 0.5, 0.5, 0.5);
            startHealingTask();
        } else {
            applyHealthChange(amount);
            blockLocation.getWorld().spawnParticle(Particle.CRIT, blockLocation.clone().add(0.5, 1.0, 0.5), 5, 0.3, 0.3, 0.3, 0.1);
        }
    }

    private void startHealingTask() {
        if (healingTask != null && !healingTask.isCancelled()) return;

        healingTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (blockLocation == null || healingQueue <= 0) {
                    this.cancel();
                    return;
                }
                int speedPerSecond;
                if (healingQueue < 99) speedPerSecond = SPEED_1;
                else if (healingQueue < 999) speedPerSecond = SPEED_2;
                else speedPerSecond = SPEED_3;

                int step = Math.max(1, speedPerSecond / 10);
                if (step > healingQueue) step = healingQueue;

                healingQueue -= step;
                applyHealthChange(step);
                blockLocation.getWorld().playSound(blockLocation, Sound.BLOCK_NOTE_BLOCK_BIT, 0.5f, 2.0f);
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void applyHealthChange(int amount) {
        this.currentHealth += amount;
        
        if (this.currentHealth <= 0) {
            this.currentHealth = 0;
            if (!isWinningState) {
                startWinCountdown();
            }
        } else {
            if (isWinningState) {
                stopWinTask();
                // --- ĐÃ XÓA THÔNG BÁO TẠI ĐÂY ---
                // Trước đây: Bukkit.broadcastMessage("§c[InfBlockWithPhu] Khối đã hồi phục...");
            }
        }
        updateHologram();
    }

    private void updateHologram() {
        if (hologram != null && !hologram.isDead()) {
            String color = currentHealth > 50 ? "§a" : (currentHealth > 0 ? "§e" : "§c");
            String status = isWinningState ? " §b(WINNING: " + countdown + "s)" : "";
            hologram.setCustomName("§c❤ " + color + currentHealth + "§7/" + maxHealth + status);
        }
    }

    private void startWinCountdown() {
        isWinningState = true;
        countdown = 10;
        runCountdownTick(); 
    }

    private void runCountdownTick() {
        if (!isWinningState || blockLocation == null) return;
        if (currentHealth > 0) {
            stopWinTask();
            return;
        }

        if (countdown > 3) {
            blockLocation.getWorld().playSound(blockLocation, "tiktok.sevensecond_sound", 1.0f, 1.0f);
        } else {
            blockLocation.getWorld().playSound(blockLocation, "tiktok.threesecond_sound", 1.0f, 1.0f);
        }
        updateHologram();

        if (countdown <= 0) {
            triggerWin();
            return;
        }

        long delay = (countdown <= 3) ? 40L : 20L;
        countdown--; 

        winTask = new BukkitRunnable() {
            @Override
            public void run() {
                runCountdownTick();
            }
        }.runTaskLater(plugin, delay);
    }

    private void stopWinTask() {
        isWinningState = false;
        if (winTask != null && !winTask.isCancelled()) {
            winTask.cancel();
        }
        updateHologram();
    }

    private void triggerWin() {
        Bukkit.broadcastMessage("§6§lVICTORY! §eBạn đã phá hủy khối thành công!");
        
        blockLocation.getWorld().playSound(blockLocation, "tiktok.win_sound", 1.0f, 1.0f);
        
        for (int i = 0; i < 20; i++) {
            spawnLowFirework(blockLocation);
        }
        
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle("§6§lYOU WIN", "§eChúc mừng chiến thắng!", 10, 70, 20);
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                resetGame();
            }
        }.runTaskLater(plugin, 100L);
    }

    public void resetGame() {
        stopWinTask();
        healingQueue = 0;
        if (healingTask != null) healingTask.cancel();
        
        currentHealth = maxHealth;
        isWinningState = false;
        updateHologram();
        if (blockLocation != null) {
            blockLocation.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, blockLocation.clone().add(0.5,0.5,0.5), 1);
        }
    }

    public void setMaxHealth(int amount) {
        this.currentHealth = amount;
        this.maxHealth = amount;
        updateHologram();
    }

    public void changeBlockType(Material mat) {
        if (blockLocation != null) blockLocation.getBlock().setType(mat);
    }

    public Location getBlockLocation() {
        return blockLocation;
    }
    
    private void spawnLowFirework(Location center) {
        if (center == null || center.getWorld() == null) return;

        double x = (random.nextDouble() - 0.5) * 3;
        double z = (random.nextDouble() - 0.5) * 3;
        Location spawnLoc = center.clone().add(0.5 + x, 1, 0.5 + z);

        Firework fw = (Firework) center.getWorld().spawnEntity(spawnLoc, EntityType.FIREWORK);
        FireworkMeta fwm = fw.getFireworkMeta();
        
        Color c1 = Color.fromRGB(random.nextInt(255), random.nextInt(255), random.nextInt(255));
        Color c2 = Color.fromRGB(random.nextInt(255), random.nextInt(255), random.nextInt(255));
        
        fwm.addEffect(FireworkEffect.builder()
                .withColor(c1)
                .withFade(c2)
                .flicker(true)
                .with(FireworkEffect.Type.BALL)
                .build());
        
        fwm.setPower(0); 
        fw.setFireworkMeta(fwm);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!fw.isDead()) {
                    fw.detonate();
                }
            }
        }.runTaskLater(plugin, 15L);
    }
}