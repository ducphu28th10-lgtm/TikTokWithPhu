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
    private final java.util.Map<java.util.UUID, Object> activeSounds = new java.util.HashMap<>();
    private final java.util.Set<java.util.UUID> myPlayerList = new java.util.HashSet<>();
    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        
        // 1. Khởi tạo các hệ thống
        soundManager = new SoundManager(this);
        licenseChecker = new LicenseChecker(this);
        
        // Đăng ký lệnh xacnhankey
        if (getCommand("xacnhankey") != null) {
            getCommand("xacnhankey").setExecutor(new LicenseCommand(this));
        }
        
        // 2. ĐĂNG KÝ LỆNH reloadsound (Đã khai báo trong plugin.yml)
        if (getCommand("reloadsound") != null) {
            getCommand("reloadsound").setExecutor(new ReloadSoundCommand(this));
        }

        // Đăng ký sự kiện
        getServer().getPluginManager().registerEvents(this, this);

        // 3. Kiểm tra License
        this.licenseValid = licenseChecker.checkLicense();
        
        getServer().getPluginManager().registerEvents(new PlayerAbilityListener(), this);
    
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
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (soundManager != null && event.getFrom().getBlockY() != event.getTo().getBlockY()) {
            soundManager.handlePlayerMove(event.getPlayer());
        }
    }

    // 4. SỰ KIỆN KHI NGƯỜI CHƠI THOÁT (Giải phóng RAM cho SoundManager)
    public void removePlayer(UUID uuid) {
        // Logic xóa người chơi khỏi Map hoặc List của bạn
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