package fr.frostbreker.onetwentyone.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Values the mod keeps in the NeoForge persistent data of vanilla entities (saved with the entity).
 */
public final class EntityDataUtil {
    private EntityDataUtil() {
    }

    public static boolean getBoolean(Entity entity, String key) {
        return entity.getEntityData().getBoolean(key);
    }

    public static void setBoolean(Entity entity, String key, boolean value) {
        NBTTagCompound data = entity.getEntityData();
        if (value) {
            data.setBoolean(key, true);
        } else {
            data.removeTag(key);
        }
    }

    public static String getString(Entity entity, String key, String fallback) {
        NBTTagCompound data = entity.getEntityData();
        return data.hasKey(key) ? data.getString(key) : fallback;
    }

    public static boolean has(Entity entity, String key) {
        return entity.getEntityData().hasKey(key);
    }

    public static void setString(Entity entity, String key, String value) {
        entity.getEntityData().setString(key, value);
    }
}
