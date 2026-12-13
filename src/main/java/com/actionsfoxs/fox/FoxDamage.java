package com.actionsfoxs.fox;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

public final class FoxDamage {
    private FoxDamage() {}

    public static boolean isWeapon(Material m) {
        if (m == null) return false;
        String n = m.name();
        return n.endsWith("_SWORD") || n.endsWith("_AXE") || n.endsWith("_PICKAXE")
            || n.endsWith("_SHOVEL") || n.endsWith("_HOE")
            || m == Material.TRIDENT || m == Material.MACE
            || m == Material.BOW || m == Material.CROSSBOW || m == Material.STICK || m == Material.BONE;
    }

    public static double baseDamage(Material m) {
        if (m == null) return 2.0;
        switch (m) {
            case WOODEN_SWORD: return 4.0;
            case GOLDEN_SWORD: return 4.0;
            case STONE_SWORD: return 5.0;
            case IRON_SWORD: return 6.0;
            case DIAMOND_SWORD: return 7.0;
            case NETHERITE_SWORD: return 8.0;
            case WOODEN_AXE: return 7.0;
            case GOLDEN_AXE: return 7.0;
            case STONE_AXE: return 9.0;
            case IRON_AXE: return 9.0;
            case DIAMOND_AXE: return 9.0;
            case NETHERITE_AXE: return 10.0;
            case WOODEN_PICKAXE: return 2.0;
            case GOLDEN_PICKAXE: return 2.0;
            case STONE_PICKAXE: return 3.0;
            case IRON_PICKAXE: return 4.0;
            case DIAMOND_PICKAXE: return 5.0;
            case NETHERITE_PICKAXE: return 6.0;
            case WOODEN_SHOVEL: return 1.5;
            case GOLDEN_SHOVEL: return 1.5;
            case STONE_SHOVEL: return 2.5;
            case IRON_SHOVEL: return 3.5;
            case DIAMOND_SHOVEL: return 4.5;
            case NETHERITE_SHOVEL: return 5.5;
            case WOODEN_HOE: return 1.0;
            case GOLDEN_HOE: return 1.0;
            case STONE_HOE: return 1.0;
            case IRON_HOE: return 2.0;
            case DIAMOND_HOE: return 3.0;
            case NETHERITE_HOE: return 4.0;
            case TRIDENT: return 9.0;
            case MACE: return 6.0;
            case STICK: return 1.0;
            case BONE: return 1.0;
            default: return 2.0;
        }
    }

    public static double calculate(ItemStack held, LivingEntity victim) {
        if (held == null || held.getType() == Material.AIR) {
            return 2.0;
        }
        Material m = held.getType();
        if (!isWeapon(m)) {
            return 2.0;
        }
        double dmg = baseDamage(m);
        int sharp = 0;
        int smite = 0;
        int bane = 0;
        int fire = 0;
        try {
            sharp = held.getEnchantmentLevel(Enchantment.SHARPNESS);
        } catch (Exception ignored) {}
        try {
            smite = held.getEnchantmentLevel(Enchantment.SMITE);
        } catch (Exception ignored) {}
        try {
            bane = held.getEnchantmentLevel(Enchantment.BANE_OF_ARTHROPODS);
        } catch (Exception ignored) {}
        try {
            fire = held.getEnchantmentLevel(Enchantment.FIRE_ASPECT);
        } catch (Exception ignored) {}
        if (sharp > 0) dmg += 0.5 * sharp + 0.5;
        if (victim != null) {
            String t = victim.getType().name();
            boolean undead = t.contains("ZOMBIE") || t.contains("SKELETON") || t.contains("WITHER") || t.equals("PIGLIN") || t.equals("ZOGLIN") || t.equals("HOGLIN");
            boolean arthro = t.contains("SPIDER") || t.contains("SILVERFISH") || t.contains("ENDERMITE") || t.contains("BEE");
            if (undead && smite > 0) dmg += 2.5 * smite;
            if (arthro && bane > 0) dmg += 2.5 * bane;
        }
        if (fire > 0 && victim != null) {
            victim.setFireTicks(80 * fire);
        }
        return dmg;
    }

    public static boolean isDivebomb(org.bukkit.entity.Fox fox, LivingEntity victim) {
        if (fox == null || victim == null) return false;
        if (fox.getLocation().getWorld() == null || victim.getLocation().getWorld() == null) return false;
        if (!fox.getLocation().getWorld().equals(victim.getLocation().getWorld())) return false;
        double dy = fox.getLocation().getY() - victim.getLocation().getY();
        if (dy < 2.5) return false;
        double dx = fox.getLocation().getX() - victim.getLocation().getX();
        double dz = fox.getLocation().getZ() - victim.getLocation().getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        if (horiz > 2.5) return false;
        if (fox.getVelocity() == null) return false;
        return fox.getVelocity().getY() < -0.6;
    }
}
