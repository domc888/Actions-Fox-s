package com.actionsfoxs.fox;

import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fox;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class FoxFollowTask extends BukkitRunnable {
    private final JavaPlugin plugin;
    private final FoxKeys keys;

    public FoxFollowTask(JavaPlugin plugin, FoxKeys keys) {
        this.plugin = plugin;
        this.keys = keys;
    }

    @Override
    public void run() {
        if (plugin == null || keys == null) return;
        for (World world : Bukkit.getWorlds()) {
            if (world == null) continue;
            for (Entity e : world.getEntities()) {
                if (!(e instanceof Fox)) continue;
                Fox fox = (Fox) e;
                try { tickFox(fox); } catch (Exception ignored) {}
            }
        }
    }

    private void tickFox(Fox fox) {
        if (fox == null || fox.isDead() || !fox.isValid()) return;
        if (!FoxData.isTamed(fox, keys)) return;
        UUID ownerId = FoxData.getOwner(fox, keys);
        if (ownerId == null) return;
        Player owner = Bukkit.getPlayer(ownerId);
        if (owner == null || !owner.isOnline()) return;
        if (owner.getWorld() == null || fox.getWorld() == null) return;
        if (!owner.getWorld().equals(fox.getWorld())) {
            // Different world: teleport to owner to keep following like a dog
            Location loc = owner.getLocation().clone().add(1, 0, 1);
            try { fox.teleport(loc); } catch (Exception ignored) {}
            return;
        }
        boolean sitting = false;
        try { sitting = fox.isSitting(); } catch (Exception ignored) {}
        if (sitting) return;
        // If fox has a combat target, let combat AI handle movement
        LivingEntity target = null;
        try { target = fox.getTarget(); } catch (Exception ignored) {}
        if (target != null) {
            if (target.isDead() || !target.isValid()) {
                try { fox.setTarget(null); } catch (Exception ignored) {}
            } else {
                // Divebomb assist: if above target and close, dive
                Location fl = fox.getLocation();
                Location tl = target.getLocation();
                if (fl != null && tl != null) {
                    double dy = fl.getY() - tl.getY();
                    double dx = fl.getX() - tl.getX();
                    double dz = fl.getZ() - tl.getZ();
                    double horiz = Math.sqrt(dx * dx + dz * dz);
                    if (dy > 3.0 && horiz < 4.0) {
                        Vector v = new Vector(-dx * 0.3, -0.9, -dz * 0.3);
                        try { fox.setVelocity(v); } catch (Exception ignored) {}
                    }
                }
                return;
            }
        }
        Location foxLoc = fox.getLocation();
        Location ownerLoc = owner.getLocation();
        if (foxLoc == null || ownerLoc == null) return;
        double distSq = foxLoc.distanceSquared(ownerLoc);
        if (distSq > 625) {
            // Too far: teleport near owner like a dog
            Location tp = ownerLoc.clone().add(1, 0, 1);
            try { fox.teleport(tp); } catch (Exception ignored) {}
            return;
        }
        if (distSq > 16) {
            // Walk to owner
            try {
                fox.getPathfinder().moveTo(owner, 1.3);
            } catch (Exception ex) {
                try { fox.getPathfinder().moveTo(ownerLoc); } catch (Exception ignored) {}
            }
        }
        try { fox.setSleeping(false); } catch (Exception ignored) {}
    }
}
