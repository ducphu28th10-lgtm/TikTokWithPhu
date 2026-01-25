package com.tiktoklive.withphu;

import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;;

public final class Plugin extends JavaPlugin implements Listener {

    private TikFinityListener tikFinityListener;
    private SoundManager soundManager;
    private LicenseChecker licenseChecker;
    private boolean licenseValid = false;
    
    // Module Trò chơi
    private InfBlockManager infBlockManager;

    private final java.util.Set<java.util.UUID> myPlayerList = new java.util.HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        WebOverlay.start(this);
        
        // 1. Khởi tạo các hệ thống
        soundManager = new SoundManager(this);
        licenseChecker = new LicenseChecker(this);
        infBlockManager = new InfBlockManager(this); // Khởi tạo Game Manager
        
        // Đăng ký lệnh xacnhankey
        if (getCommand("xacnhankey") != null) {
            getCommand("xacnhankey").setExecutor(new LicenseCommand(this));
        }
        
        // Đăng ký lệnh reloadsound
        if (getCommand("reloadsound") != null) {
            getCommand("reloadsound").setExecutor(new ReloadSoundCommand(this));
        }

        // ĐĂNG KÝ LỆNH GAME VÀ TAB COMPLETE
        if (getCommand("phu_infblock") != null) {
            InfBlockCommand cmdExecutor = new InfBlockCommand(this, infBlockManager);
            getCommand("phu_infblock").setExecutor(cmdExecutor);
            getCommand("phu_infblock").setTabCompleter(cmdExecutor);
        }
        
        // ĐĂNG KÝ LỆNH PHU RELOAD
        if (getCommand("phu_reload") != null) {
        getCommand("phu_reload").setExecutor(new PhuReloadCommand());
        }

        // ĐĂNG KÝ LỆNH RANDOM
        if (getCommand("random") != null) {
            getCommand("random").setExecutor(new RandomCommand(this));
        }
        // ĐĂNG KÝ LỆNH TEST
        if (getCommand("test") != null) {
            getCommand("test").setExecutor(new TestGiftCommand(this));
        }

        // Đăng ký sự kiện
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new PlayerAbilityListener(), this);
        getServer().getPluginManager().registerEvents(new InfBlockListener(infBlockManager), this); // Đăng ký sự kiện game

        // Kiểm tra License
        this.licenseValid = licenseChecker.checkLicense();
    
        getLogger().info("=== Da kich hoat bao ve va bay! ===");

        if (licenseValid) {
            getLogger().info("✅ TikTokWithPhu đã được kích hoạt thành công!");
            initTikFinity();
        } else {
            getLogger().warning("❌ Plugin đang chạy ở chế độ GIỚI HẠN (Chưa kích hoạt key)");
        }
    }

    @Override
    public void onDisable() {
        if (tikFinityListener != null) {
            tikFinityListener.disconnect();
        }
        if (infBlockManager != null) {
            infBlockManager.removeBlock(); // Dọn dẹp khối khi tắt server
        }
        WebOverlay.stop();
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (soundManager != null && event.getFrom().getBlockY() != event.getTo().getBlockY()) {
            soundManager.handlePlayerMove(event.getPlayer());
        }
    }

    public void removePlayer(UUID uuid) {
        myPlayerList.remove(uuid);
    }

    public void initTikFinity() {
        if (tikFinityListener == null) {
            tikFinityListener = new TikFinityListener(this);
        }
        tikFinityListener.connect();
    }

    // === GETTER & SETTER ===
    public SoundManager getSoundManager() { return soundManager; }
    public LicenseChecker getLicenseChecker() { return licenseChecker; }
    public TikFinityListener getTikFinityListener() { return tikFinityListener; }
    public boolean isLicenseValid() { return licenseValid; }

    public void setLicenseValid(boolean valid) { 
        this.licenseValid = valid;
        if (valid) {
            initTikFinity();
            broadcastLicenseSuccess();
        }
    }

    private void broadcastLicenseSuccess() {
        String msg = "§a[TikTok] §ePlugin đã được kích hoạt thành công!";
        Bukkit.getConsoleSender().sendMessage(msg);
        for (org.bukkit.entity.Player p : Bukkit.getOnlinePlayers()) {
            p.sendMessage(msg);
        }
    }
}