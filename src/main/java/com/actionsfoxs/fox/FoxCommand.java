package com.actionsfoxs.fox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class FoxCommand implements TabExecutor {
    private final JavaPlugin plugin;
    private final FoxKeys keys;
    private static final List<String> SUBS = Arrays.asList("sit", "stand", "list", "release", "give", "info");

    public FoxCommand(JavaPlugin plugin, FoxKeys keys) {
        this.plugin = plugin;
        this.keys = keys;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this.");
            return true;
        }
        Player player = (Player) sender;
        if (args == null || args.length == 0) {
            player.sendMessage("Usage: /" + label + " <sit|stand|list|release|give|info> [player]");
            return true;
        }
        String sub = args[0].toLowerCase();
        if (sub.equals("sit")) {
            int n = setSitting(player, true);
            player.sendMessage(n + " fox(es) now sitting.");
            return true;
        }
        if (sub.equals("stand")) {
            int n = setSitting(player, false);
            player.sendMessage(n + " fox(es) now standing.");
            return true;
        }
        if (sub.equals("list")) {
            int n = countFoxes(player.getUniqueId());
            player.sendMessage("You have " + n + " tamed fox(es).");
            return true;
        }
        if (sub.equals("info")) {
            player.sendMessage("Tame: right-click a fox with 1 sweet berry.");
            player.sendMessage("Give weapon: right-click your fox with an axe or sword.");
            player.sendMessage("Fox fights anyone you hit, with your weapon damage. Divebomb from above = crit.");
            player.sendMessage("Sit/stand: sneak + right-click with empty hand, or /" + label + " sit / stand.");
            return true;
        }
        if (sub.equals("release")) {
            if (args.length >= 2 && args[1].equalsIgnoreCase("all")) {
                int n = releaseAll(player);
                player.sendMessage("Released " + n + " fox(es).");
                return true;
            }
            Fox near = nearestFox(player, 6);
            if (near == null) {
                player.sendMessage("No tamed fox near you. Use /" + label + " release all to release all.");
                return true;
            }
            FoxData.clearOwner(near, keys);
            try { near.setFirstTrustedPlayer(null); } catch (Exception ignored) {}
            try { near.setSitting(false); } catch (Exception ignored) {}
            player.sendMessage("Fox released.");
            return true;
        }
        if (sub.equals("give")) {
            if (args.length < 2) {
                player.sendMessage("Usage: /" + label + " give <player>");
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                player.sendMessage("Player not found: " + args[1]);
                return true;
            }
            Fox near = nearestFox(player, 6);
            if (near == null) {
                player.sendMessage("No tamed fox near you.");
                return true;
            }
            FoxData.setOwner(near, keys, target.getUniqueId());
            try { near.setFirstTrustedPlayer(target); } catch (Exception ignored) {}
            player.sendMessage("Fox given to " + target.getName() + ".");
            target.sendMessage(player.getName() + " gave you a fox.");
            return true;
        }
        player.sendMessage("Unknown subcommand. Use: sit, stand, list, release, give, info");
        return true;
    }

    private int setSitting(Player owner, boolean sit) {
        int n = 0;
        UUID id = owner.getUniqueId();
        for (World w : Bukkit.getWorlds()) {
            if (w == null) continue;
            for (Entity e : w.getEntities()) {
                if (!(e instanceof Fox)) continue;
                Fox fox = (Fox) e;
                if (!FoxData.isOwner(fox, keys, id)) continue;
                try {
                    fox.setSitting(sit);
                    if (sit) fox.setTarget(null);
                    n++;
                } catch (Exception ignored) {}
            }
        }
        return n;
    }

    private int countFoxes(UUID id) {
        int n = 0;
        for (World w : Bukkit.getWorlds()) {
            if (w == null) continue;
            for (Entity e : w.getEntities()) {
                if (!(e instanceof Fox)) continue;
                if (FoxData.isOwner((Fox) e, keys, id)) n++;
            }
        }
        return n;
    }

    private int releaseAll(Player owner) {
        int n = 0;
        UUID id = owner.getUniqueId();
        for (World w : Bukkit.getWorlds()) {
            if (w == null) continue;
            for (Entity e : w.getEntities()) {
                if (!(e instanceof Fox)) continue;
                Fox fox = (Fox) e;
                if (!FoxData.isOwner(fox, keys, id)) continue;
                FoxData.clearOwner(fox, keys);
                try { fox.setFirstTrustedPlayer(null); } catch (Exception ignored) {}
                try { fox.setSitting(false); } catch (Exception ignored) {}
                n++;
            }
        }
        return n;
    }

    private Fox nearestFox(Player owner, double range) {
        Fox best = null;
        double bestSq = range * range;
        UUID id = owner.getUniqueId();
        World w = owner.getWorld();
        if (w == null) return null;
        for (Entity e : w.getNearbyEntities(owner.getLocation(), range, range, range)) {
            if (!(e instanceof Fox)) continue;
            Fox fox = (Fox) e;
            if (!FoxData.isOwner(fox, keys, id)) continue;
            double d = e.getLocation().distanceSquared(owner.getLocation());
            if (d <= bestSq) {
                bestSq = d;
                best = fox;
            }
        }
        return best;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args == null) return Collections.emptyList();
        if (args.length == 1) {
            List<String> out = new ArrayList<>();
            for (String s : SUBS) {
                if (s.startsWith(args[0].toLowerCase())) out.add(s);
            }
            return out;
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give")) {
                List<String> out = new ArrayList<>();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) out.add(p.getName());
                }
                return out;
            }
            if (args[0].equalsIgnoreCase("release")) {
                if ("all".startsWith(args[1].toLowerCase())) return Arrays.asList("all");
            }
        }
        return Collections.emptyList();
    }
}
