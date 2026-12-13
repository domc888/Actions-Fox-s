package com.actionsfoxs.fox;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.plugin.java.JavaPlugin;

public class FoxTameListener implements Listener {
    private final JavaPlugin plugin;
    private final FoxKeys keys;

    public FoxTameListener(JavaPlugin plugin, FoxKeys keys) {
        this.plugin = plugin;
        this.keys = keys;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        if (event == null) return;
        Entity clicked = event.getRightClicked();
        if (!(clicked instanceof Fox)) return;
        Fox fox = (Fox) clicked;
        if (fox.isDead() || !fox.isValid()) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        Player player = event.getPlayer();
        if (player == null) return;
        ItemStack inHand = player.getInventory().getItemInMainHand();
        if (inHand == null) return;
        Material heldType = inHand.getType();

        // Taming with 1 sweet berry
        if (heldType == Material.SWEET_BERRIES) {
            if (FoxData.isTamed(fox, keys)) {
                if (FoxData.isOwner(fox, keys, player.getUniqueId())) {
                    player.sendMessage("This fox is already yours.");
                } else {
                    player.sendMessage("This fox already belongs to someone else.");
                }
                event.setCancelled(true);
                return;
            }
            // Consume exactly 1 berry
            int amt = inHand.getAmount();
            if (amt <= 1) {
                player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            } else {
                inHand.setAmount(amt - 1);
                player.getInventory().setItemInMainHand(inHand);
            }
            FoxData.setOwner(fox, keys, player.getUniqueId());
            try { fox.setFirstTrustedPlayer(player); } catch (Exception ignored) {}
            try { fox.setPersistent(true); } catch (Exception ignored) {}
            try { fox.setRemoveWhenFarAway(false); } catch (Exception ignored) {}
            try { fox.setSitting(false); } catch (Exception ignored) {}
            try { fox.setSleeping(false); } catch (Exception ignored) {}
            try {
                fox.getWorld().spawnParticle(Particle.HEART, fox.getLocation().add(0, 1, 0), 8, 0.5, 0.5, 0.5, 0.0);
            } catch (Exception ignored) {}
            try {
                fox.getWorld().playSound(fox.getLocation(), Sound.ENTITY_FOX_AMBIENT, 1.0f, 1.0f);
            } catch (Exception ignored) {}
            player.sendMessage("Fox tamed! It will now follow you and fight for you. Give it a weapon by right-clicking it with one.");
            event.setCancelled(true);
            return;
        }

        // Only owner can interact further
        if (!FoxData.isTamed(fox, keys)) return;
        if (!FoxData.isOwner(fox, keys, player.getUniqueId())) {
            player.sendMessage("This fox belongs to someone else.");
            event.setCancelled(true);
            return;
        }

        // Sneak + empty hand = toggle sit
        if (player.isSneaking() && (heldType == Material.AIR)) {
            boolean sitting = false;
            try { sitting = fox.isSitting(); } catch (Exception ignored) {}
            try {
                fox.setSitting(!sitting);
                if (!sitting) {
                    try { fox.setTarget(null); } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
            player.sendMessage(!sitting ? "Fox is now sitting." : "Fox is now standing.");
            event.setCancelled(true);
            return;
        }

        // Give weapon / item to fox: right-click with item while NOT sneaking
        if (heldType != Material.AIR && FoxDamage.isWeapon(heldType)) {
            EntityEquipment eq = null;
            try { eq = fox.getEquipment(); } catch (Exception ignored) {}
            if (eq == null) return;
            ItemStack current = null;
            try { current = eq.getItemInMainHand(); } catch (Exception ignored) {}
            // Drop old item if it exists and is not air
            if (current != null && current.getType() != Material.AIR) {
                try {
                    fox.getWorld().dropItemNaturally(fox.getLocation(), current.clone());
                } catch (Exception ignored) {}
            }
            ItemStack give = inHand.clone();
            give.setAmount(1);
            try { eq.setItemInMainHand(give); } catch (Exception ignored) {}
            try { eq.setItemInMainHandDropChance(0.0f); } catch (Exception ignored) {}
            // Consume 1 from player
            int amt2 = inHand.getAmount();
            if (amt2 <= 1) {
                player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            } else {
                inHand.setAmount(amt2 - 1);
                player.getInventory().setItemInMainHand(inHand);
            }
            player.sendMessage("Fox now holds a " + heldType.name().toLowerCase().replace('_', ' ') + ". It will deal player damage with it.");
            event.setCancelled(true);
        }
    }
}
