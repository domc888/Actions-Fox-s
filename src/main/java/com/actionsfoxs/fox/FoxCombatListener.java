package com.actionsfoxs.fox;

import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fox;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.World;

public class FoxCombatListener implements Listener {
    private final JavaPlugin plugin;
    private final FoxKeys keys;

    public FoxCombatListener(JavaPlugin plugin, FoxKeys keys) {
        this.plugin = plugin;
        this.keys = keys;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onOwnerHits(EntityDamageByEntityEvent event) {
        if (event == null) return;
        Entity damager = event.getDamager();
        Entity victim = event.getEntity();
        if (!(damager instanceof Player)) return;
        if (!(victim instanceof LivingEntity)) return;
        Player owner = (Player) damager;
        LivingEntity target = (LivingEntity) victim;
        // Do not make foxes attack the owner's own foxes or the owner
        if (target instanceof Fox && FoxData.isOwner((Fox) target, keys, owner.getUniqueId())) return;
        World w = owner.getWorld();
        if (w == null) return;
        // Command all owned foxes nearby to attack the same target
        for (Entity e : w.getNearbyEntities(owner.getLocation(), 40, 40, 40)) {
            if (!(e instanceof Fox)) continue;
            Fox fox = (Fox) e;
            if (!FoxData.isOwner(fox, keys, owner.getUniqueId())) continue;
            if (fox.isDead() || !fox.isValid()) continue;
            boolean sitting = false;
            try { sitting = fox.isSitting(); } catch (Exception ignored) {}
            if (sitting) continue;
            try { fox.setTarget(target); } catch (Exception ignored) {}
            try { fox.setSleeping(false); } catch (Exception ignored) {}
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFoxHits(EntityDamageByEntityEvent event) {
        if (event == null) return;
        Entity damager = event.getDamager();
        Entity victimEnt = event.getEntity();
        if (!(damager instanceof Fox)) return;
        Fox fox = (Fox) damager;
        if (!FoxData.isTamed(fox, keys)) return;
        if (!(victimEnt instanceof LivingEntity)) return;
        LivingEntity victim = (LivingEntity) victimEnt;
        UUID ownerId = FoxData.getOwner(fox, keys);
        // No friendly fire on owner or owner's foxes
        if (victim instanceof Player && ownerId != null && ((Player) victim).getUniqueId().equals(ownerId)) {
            event.setCancelled(true);
            return;
        }
        if (victim instanceof Fox && ownerId != null && FoxData.isOwner((Fox) victim, keys, ownerId)) {
            event.setCancelled(true);
            return;
        }
        // Calculate player-equivalent damage from held weapon
        EntityEquipment eq = null;
        try { eq = fox.getEquipment(); } catch (Exception ignored) {}
        ItemStack held = null;
        if (eq != null) {
            try { held = eq.getItemInMainHand(); } catch (Exception ignored) {}
        }
        double dmg = FoxDamage.calculate(held, victim);
        boolean dive = FoxDamage.isDivebomb(fox, victim);
        if (dive) {
            dmg = dmg * 1.5;
            try {
                World world = fox.getWorld();
                if (world != null) {
                    world.spawnParticle(Particle.CRIT, victim.getLocation().add(0, 1, 0), 12, 0.4, 0.4, 0.4, 0.1);
                    world.playSound(victim.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);
                }
            } catch (Exception ignored) {}
        }
        // No crit unless divebomb: we override vanilla damage completely
        try { event.setDamage(dmg); } catch (Exception ignored) {}
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFoxPickup(EntityPickupItemEvent event) {
        if (event == null) return;
        Entity ent = event.getEntity();
        if (!(ent instanceof Fox)) return;
        Fox fox = (Fox) ent;
        if (!FoxData.isTamed(fox, keys)) return;
        if (event.getItem() == null) return;
        ItemStack picking = null;
        try { picking = event.getItem().getItemStack(); } catch (Exception ignored) {}
        if (picking == null) return;
        EntityEquipment eq = null;
        try { eq = fox.getEquipment(); } catch (Exception ignored) {}
        if (eq == null) return;
        ItemStack current = null;
        try { current = eq.getItemInMainHand(); } catch (Exception ignored) {}
        if (current == null || current.getType() == Material.AIR) {
            // Empty mouth: allow pickup, vanilla will put it in mouth
            return;
        }
        // Has a weapon: do not let it swap weapon for junk
        if (FoxDamage.isWeapon(current.getType())) {
            if (!FoxDamage.isWeapon(picking.getType())) {
                event.setCancelled(true);
                return;
            }
            // Allow only if new weapon deals more base damage
            if (FoxDamage.baseDamage(picking.getType()) <= FoxDamage.baseDamage(current.getType())) {
                event.setCancelled(true);
                return;
            }
        }
        // Has non-weapon in mouth: allow weapon pickup to replace it
        if (!FoxDamage.isWeapon(current.getType()) && FoxDamage.isWeapon(picking.getType())) {
            return;
        }
        // Otherwise keep current item
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFoxDeath(EntityDeathEvent event) {
        if (event == null) return;
        Entity ent = event.getEntity();
        if (!(ent instanceof Fox)) return;
        Fox fox = (Fox) ent;
        if (!FoxData.isTamed(fox, keys)) return;
        // Drop held weapon on death so it is not lost
        EntityEquipment eq = null;
        try { eq = fox.getEquipment(); } catch (Exception ignored) {}
        if (eq != null) {
            ItemStack held = null;
            try { held = eq.getItemInMainHand(); } catch (Exception ignored) {}
            if (held != null && held.getType() != Material.AIR) {
                try {
                    World w = fox.getWorld();
                    if (w != null) w.dropItemNaturally(fox.getLocation(), held.clone());
                } catch (Exception ignored) {}
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerHitsOwnFox(EntityDamageByEntityEvent event) {
        if (event == null) return;
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof Fox)) return;
        Player p = (Player) event.getDamager();
        Fox fox = (Fox) event.getEntity();
        if (FoxData.isOwner(fox, keys, p.getUniqueId())) {
            // Prevent accidental friendly fire when not sneaking
            if (!p.isSneaking()) {
                event.setCancelled(true);
            }
        }
    }
}
