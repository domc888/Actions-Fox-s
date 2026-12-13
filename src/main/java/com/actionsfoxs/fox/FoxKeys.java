package com.actionsfoxs.fox;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public class FoxKeys {
    public final NamespacedKey ownerKey;
    public final NamespacedKey sittingKey;

    public FoxKeys(JavaPlugin plugin) {
        this.ownerKey = new NamespacedKey(plugin, "owner_uuid");
        this.sittingKey = new NamespacedKey(plugin, "sitting");
    }
}
