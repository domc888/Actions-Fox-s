package com.actionsfoxs.fox;

import java.util.UUID;
import org.bukkit.entity.Fox;
import org.bukkit.persistence.PersistentDataType;

public final class FoxData {
    private FoxData() {}

    public static boolean isTamed(Fox fox, FoxKeys keys) {
        if (fox == null || keys == null) return false;
        if (fox.isDead() || !fox.isValid()) return false;
        String s = fox.getPersistentDataContainer().get(keys.ownerKey, PersistentDataType.STRING);
        return s != null && !s.isEmpty();
    }

    public static UUID getOwner(Fox fox, FoxKeys keys) {
        if (fox == null || keys == null) return null;
        String s = fox.getPersistentDataContainer().get(keys.ownerKey, PersistentDataType.STRING);
        if (s == null || s.isEmpty()) return null;
        try {
            return UUID.fromString(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static boolean isOwner(Fox fox, FoxKeys keys, UUID uuid) {
        if (fox == null || uuid == null) return false;
        UUID owner = getOwner(fox, keys);
        return owner != null && owner.equals(uuid);
    }

    public static void setOwner(Fox fox, FoxKeys keys, UUID uuid) {
        if (fox == null || keys == null || uuid == null) return;
        fox.getPersistentDataContainer().set(keys.ownerKey, PersistentDataType.STRING, uuid.toString());
    }

    public static void clearOwner(Fox fox, FoxKeys keys) {
        if (fox == null || keys == null) return;
        fox.getPersistentDataContainer().remove(keys.ownerKey);
        fox.getPersistentDataContainer().remove(keys.sittingKey);
    }
}
