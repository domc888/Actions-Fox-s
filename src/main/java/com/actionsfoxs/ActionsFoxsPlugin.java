package com.actionsfoxs;

import com.actionsfoxs.fox.FoxCombatListener;
import com.actionsfoxs.fox.FoxCommand;
import com.actionsfoxs.fox.FoxFollowTask;
import com.actionsfoxs.fox.FoxKeys;
import com.actionsfoxs.fox.FoxTameListener;
import org.bukkit.plugin.java.JavaPlugin;

public class ActionsFoxsPlugin extends JavaPlugin {
    private FoxKeys keys;
    private FoxFollowTask followTask;

    @Override
    public void onEnable() {
        this.keys = new FoxKeys(this);
        FoxTameListener tame = new FoxTameListener(this, keys);
        FoxCombatListener combat = new FoxCombatListener(this, keys);
        getServer().getPluginManager().registerEvents(tame, this);
        getServer().getPluginManager().registerEvents(combat, this);
        FoxCommand cmd = new FoxCommand(this, keys);
        if (getCommand("actionsfox") != null) {
            getCommand("actionsfox").setExecutor(cmd);
            getCommand("actionsfox").setTabCompleter(cmd);
        }
        if (getCommand("fox") != null) {
            getCommand("fox").setExecutor(cmd);
            getCommand("fox").setTabCompleter(cmd);
        }
        this.followTask = new FoxFollowTask(this, keys);
        this.followTask.runTaskTimer(this, 0L, 10L);
        getLogger().info("Actions Fox's enabled.");
    }

    @Override
    public void onDisable() {
        if (followTask != null) {
            try { followTask.cancel(); } catch (Exception ignored) {}
        }
    }

    public FoxKeys getKeys() {
        return keys;
    }
}
