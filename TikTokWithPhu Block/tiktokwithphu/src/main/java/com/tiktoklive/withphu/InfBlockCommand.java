package com.tiktoklive.withphu;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener; // Import Listener
import org.bukkit.event.block.BlockBreakEvent; // Import sự kiện đập block
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.StringUtil;

import java.util.*;

// Thêm "implements Listener" để class này có thể lắng nghe sự kiện đập block
public class InfBlockCommand implements CommandExecutor, TabCompleter, Listener {
    private final Plugin plugin;
    private final InfBlockManager manager;

    private final Map<UUID, Integer> cageTimers = new HashMap<>();
    // Lưu danh sách vị trí các block của nhà tù để bảo vệ
    private final Map<UUID, List<Location>> activeCages = new HashMap<>();
    private BukkitTask cageTask;

    public InfBlockCommand(Plugin plugin, InfBlockManager manager) {
        this.plugin = plugin;
        this.manager = manager;
        
        // --- TỰ ĐỘNG ĐĂNG KÝ BẢO VỆ ---
        // Dòng này giúp plugin biết rằng: "Hãy chặn người chơi đập phá ở class này"
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    // --- SỰ KIỆN CHẶN ĐẬP PHÁ NHÀ TÙ ---
    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        // Nếu không có nhà tù nào đang hoạt động thì bỏ qua cho đỡ lag
        if (activeCages.isEmpty()) return;

        Location brokenLoc = e.getBlock().getLocation();

        // Duyệt qua tất cả các nhà tù đang tồn tại
        for (List<Location> cageBlocks : activeCages.values()) {
            // Nếu khối bị đập nằm trong danh sách khối của nhà tù
            if (cageBlocks.contains(brokenLoc)) {
                e.setCancelled(true); // CHẶN NGAY LẬP TỨC
                e.getPlayer().sendMessage("§c§lKHÔNG THỂ PHÁ HỦY NHÀ TÙ!");
                e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.BLOCK_ANVIL_PLACE, 0.5f, 2f);
                return;
            }
        }
    }
    // -------------------------------------

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) return false;

        Player p = (sender instanceof Player) ? (Player) sender : null;

        switch (args[0].toLowerCase()) {
            case "create":
                if (p != null) manager.createBlock(p);
                break;
            case "delete":
                manager.removeBlock();
                sender.sendMessage("§cĐã xóa khối.");
                break;
            case "pickaxe":
                if (p != null) {
                    ItemStack pickaxe = new ItemStack(Material.DIAMOND_PICKAXE);
                    ItemMeta meta = pickaxe.getItemMeta();
                    if (meta != null) {
                        meta.setUnbreakable(true);
                        pickaxe.setItemMeta(meta);
                    }
                    pickaxe.addUnsafeEnchantment(Enchantment.DIG_SPEED, 10);
                    p.getInventory().addItem(pickaxe);
                    p.sendMessage("§aĐã nhận Cúp Vĩnh Cửu (Efficiency 10, Unbreakable)!");
                }
                break;
            case "fast":
                if (args.length >= 2) {
                    try {
                        int seconds = Integer.parseInt(args[1]);
                        boolean applied = false;
                        for (Player target : Bukkit.getOnlinePlayers()) {
                            ItemStack item = target.getInventory().getItemInMainHand();
                            if (item.getType() != Material.AIR && item.getType().toString().contains("PICKAXE")) {
                                applyFastEnchant(target, item, seconds);
                                applied = true;
                            }
                        }
                        if (applied) {
                            sender.sendMessage("§b§l[InfBlock] §eĐã kích hoạt tốc độ đào siêu cấp!");
                        }
                    } catch (NumberFormatException e) { sender.sendMessage("§cSố giây không hợp lệ."); }
                }
                break;
            case "cage":
                int cageTime = 5;
                if (args.length >= 2) {
                    try { cageTime = Integer.parseInt(args[1]); } catch(Exception e){}
                }
                Location centerLoc = null;
                if (manager.getBlockLocation() != null) {
                    centerLoc = manager.getBlockLocation();
                } else if (p != null) {
                    centerLoc = p.getLocation().getBlock().getLocation().subtract(0, 1, 0); 
                }
                if (centerLoc != null) {
                    for (Player target : Bukkit.getOnlinePlayers()) {
                        applyCage(target, centerLoc, cageTime);
                    }
                }
                break;
            case "+":
                if (args.length >= 2) manager.updateHealth(Integer.parseInt(args[1]));
                break;
            case "-":
                if (args.length >= 2) manager.updateHealth(-Integer.parseInt(args[1]));
                break;
            case "set":
                if (args.length >= 2) manager.setMaxHealth(Integer.parseInt(args[1]));
                break;
            case "changeblock":
                if (args.length >= 2) {
                    try {
                        Material mat = Material.valueOf(args[1].toUpperCase());
                        manager.changeBlockType(mat);
                        sender.sendMessage("§aĐã đổi loại khối thành: " + mat.name());
                    } catch (Exception e) { sender.sendMessage("§cBlock không hợp lệ!"); }
                }
                break;
            case "slow":
                applyEffectToAll(PotionEffectType.SLOW_DIGGING, args);
                break;
            case "blind":
                applyEffectToAll(PotionEffectType.BLINDNESS, args);
                break;
            case "zombie":
                spawnZombie(p, args, false);
                break;
            case "zombie_jack":
                spawnZombie(p, args, true);
                break;
            case "tnt":
                if (p != null) p.getWorld().spawnEntity(p.getLocation(), EntityType.PRIMED_TNT);
                break;
            case "lightning":
                if (p != null) p.getWorld().strikeLightning(p.getLocation());
                break;
            case "trap":
                if (p != null && args.length >= 3) handleTrap(p, args);
                break;
        }
        return true;
    }

    private void applyCage(Player p, Location baseBlockLoc, int seconds) {
        UUID uuid = p.getUniqueId();
        if (cageTimers.containsKey(uuid)) {
            int currentSeconds = cageTimers.get(uuid);
            int newSeconds = currentSeconds + seconds;

            if (seconds > 0) {
                cageTimers.put(uuid, newSeconds);
                p.sendMessage("§c§l[!] §eĐã bị cộng dồn thêm " + seconds + " giây tù! (Tổng: " + newSeconds + "s)");
                p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_USE, 1f, 1.5f);
            } else {
                if (newSeconds <= 0) {
                    releasePlayer(uuid);
                    p.sendMessage("§a§l[Lucky Pig] §eBạn đã được trả tự do sớm!");
                } else {
                    cageTimers.put(uuid, newSeconds);
                    int reduced = -seconds;
                    p.sendMessage("§a§l[Lucky Pig] §eĐã giảm " + reduced + " giây tù! (Còn: " + newSeconds + "s)");
                    p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 2f);
                }
            }
        } else {
            if (seconds > 0) {
                buildFloatingPrison(p, baseBlockLoc);
                cageTimers.put(uuid, seconds);
                startCageTask();
            } else {
                p.sendMessage("§a§l[Lucky Pig] §eBạn nhận được vé giảm án tù, nhưng may quá bạn đang tự do!");
            }
        }
    }

    private void buildFloatingPrison(Player p, Location baseBlockLoc) {
        List<Location> prisonBlocks = new ArrayList<>();
        int floorLevel = 5; 
        Location floorCenter = baseBlockLoc.clone().add(0, floorLevel, 0);
        for (int y = 0; y <= 3; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    Location loc = floorCenter.clone().add(x, y, z);
                    if (y == 0 || y == 3) {
                        loc.getBlock().setType(Material.BEDROCK);
                        prisonBlocks.add(loc);
                    } else {
                        if (x == 0 && z == 0) {
                            loc.getBlock().setType(Material.AIR);
                        } else {
                            loc.getBlock().setType(Material.IRON_BARS);
                            prisonBlocks.add(loc);
                        }
                    }
                }
            }
        }
        activeCages.put(p.getUniqueId(), prisonBlocks);
        Location prisonInside = floorCenter.clone().add(0.5, 1, 0.5);
        prisonInside.setPitch(90); 
        p.teleport(prisonInside);
        p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 1f);
    }

    private void startCageTask() {
        if (cageTask != null && !cageTask.isCancelled()) return;
        cageTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (cageTimers.isEmpty()) {
                    this.cancel();
                    cageTask = null;
                    return;
                }
                List<UUID> toRelease = new ArrayList<>();
                for (Map.Entry<UUID, Integer> entry : cageTimers.entrySet()) {
                    UUID uuid = entry.getKey();
                    int timeLeft = entry.getValue();
                    Player p = Bukkit.getPlayer(uuid);
                    if (p != null && p.isOnline()) {
                        p.sendTitle("§c☠ BỊ NHỐT ☠", "§eThoát sau: §c" + timeLeft + "s", 0, 25, 5);
                        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1f, 2f);
                    }
                    timeLeft--;
                    if (timeLeft <= 0) {
                        toRelease.add(uuid);
                    } else {
                        cageTimers.put(uuid, timeLeft);
                    }
                }
                for (UUID uuid : toRelease) {
                    releasePlayer(uuid);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void releasePlayer(UUID uuid) {
        cageTimers.remove(uuid);
        List<Location> blocks = activeCages.remove(uuid);
        if (blocks != null) {
            for (Location l : blocks) {
                l.getBlock().setType(Material.AIR);
            }
        }
        Player p = Bukkit.getPlayer(uuid);
        if (p != null && p.isOnline()) {
            p.sendTitle("§aGIẢI THOÁT!", "§7Rơi tự do...", 0, 20, 10);
            p.playSound(p.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 0.5f);
        }
    }

    private void applyFastEnchant(Player target, ItemStack item, int seconds) {
        int oldLevel = item.getEnchantmentLevel(Enchantment.DIG_SPEED);
        item.addUnsafeEnchantment(Enchantment.DIG_SPEED, 50);
        target.sendMessage("§b§lSUPER CHARGE! §eCúp được cường hóa Efficiency 50 trong " + seconds + "s!");
        new BukkitRunnable() {
            @Override
            public void run() {
                if (item.getType() != Material.AIR) {
                    if (oldLevel > 0) item.addUnsafeEnchantment(Enchantment.DIG_SPEED, oldLevel);
                    else item.removeEnchantment(Enchantment.DIG_SPEED);
                    target.sendMessage("§c§lHết giờ! §eCúp đã trở về trạng thái bình thường.");
                }
            }
        }.runTaskLater(plugin, seconds * 20L);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            List<String> commands = Arrays.asList("create", "delete", "pickaxe", "+", "-", "set", "changeblock", "slow", "fast", "zombie", "zombie_jack", "tnt", "lightning", "trap", "blind", "cage");
            StringUtil.copyPartialMatches(args[0], commands, completions);
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("changeblock") || args[0].equalsIgnoreCase("trap")) {
                List<String> materials = new ArrayList<>();
                for (Material mat : Material.values()) {
                    if (mat.isBlock()) materials.add(mat.name());
                }
                StringUtil.copyPartialMatches(args[1], materials, completions);
            } 
        }
        Collections.sort(completions);
        return completions;
    }

    private void applyEffectToAll(PotionEffectType type, String[] args) {
        if (args.length < 2) return;
        try {
            int seconds = Integer.parseInt(args[1]);
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.addPotionEffect(new PotionEffect(type, seconds * 20, 1));
            }
        } catch (NumberFormatException e) { }
    }

    private void spawnZombie(Player p, String[] args, boolean isJack) {
        if (p == null) return;
        String name = (args.length >= 2) ? args[1] : "Zombie";
        Zombie z = (Zombie) p.getWorld().spawnEntity(p.getLocation().add(2, 0, 2), EntityType.ZOMBIE);
        z.setCustomName(name.replace("_", " "));
        z.setCustomNameVisible(true);
        if (isJack) z.getEquipment().setHelmet(new ItemStack(Material.CARVED_PUMPKIN));
    }

    private void handleTrap(Player p, String[] args) {
        try {
            Material mat = Material.valueOf(args[1].toUpperCase());
            int time = Integer.parseInt(args[2]);
            Location center = p.getLocation();
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && z == 0) continue; 
                    center.clone().add(x, 0, z).getBlock().setType(mat);
                }
            }
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && z == 0) continue;
                        center.clone().add(x, 0, z).getBlock().setType(Material.AIR);
                    }
                }
            }, time * 20L);
        } catch (Exception e) { p.sendMessage("§cLỗi cú pháp trap!"); }
    }
}