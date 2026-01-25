package com.tiktoklive.withphu;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class InfBlockListener implements Listener {
    private final InfBlockManager manager;

    public InfBlockListener(InfBlockManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
         // 1. Kiểm tra xem Game có đang chạy không (có khối nào không)
         if (manager.getBlockLocation() == null) return;
         
         // 2. So sánh vị trí block vừa bị phá với vị trí khối vô tận
         if (e.getBlock().getLocation().equals(manager.getBlockLocation())) {
             
             // 3. Quan trọng: Hủy sự kiện để khối KHÔNG biến mất
             e.setCancelled(true); 
             
             // 4. Trừ 1 máu
             manager.updateHealth(-1);
             
             // (Tùy chọn) Nếu muốn hiện thông báo cho người chơi biết
             // e.getPlayer().sendMessage("§e-1 HP");
         }
    }
}