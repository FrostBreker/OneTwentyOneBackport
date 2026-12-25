package fr.frostbreker.onetwentyone.mannequin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import javax.annotation.Nullable;
import java.util.UUID;

/** Reads and writes the data of a mannequin the way the game does since 1.21.9. */
public final class MannequinTags {
    public static final byte ALL_LAYERS = 127;

    private MannequinTags() {
    }

    /** The profile is a name alone, or a name, an id, properties and pictures. */
    public static NBTTagCompound profile(@Nullable NBTBase tag) {
        NBTTagCompound profile = new NBTTagCompound();
        if (tag instanceof NBTTagString) {
            profile.setString("name", ((NBTTagString) tag).getString());
        } else if (tag instanceof NBTTagCompound) {
            NBTTagCompound given = (NBTTagCompound) tag;
            for (String key : new String[]{"name", "id", "idMost", "idLeast", "properties", "texture", "cape", "elytra", "model"}) {
                if (given.hasKey(key)) {
                    profile.setTag(key, given.getTag(key).copy());
                }
            }
        }
        return profile;
    }

    /** The picture of a player with this path, or null. */
    @Nullable
    public static String picture(NBTTagCompound profile, String key) {
        String path = profile.getString(key);
        if (path.isEmpty()) {
            return null;
        }
        // This version only knows two of the players of the game, in another folder.
        path = path.replaceFirst("^((minecraft:)?entity/)player/wide/[a-z]+$", "$1steve").replaceFirst("^((minecraft:)?entity/)player/slim/[a-z]+$", "$1alex");
        int colon = path.indexOf(':');
        return path.substring(0, colon + 1) + "textures/" + path.substring(colon + 1) + ".png";
    }

    @Nullable
    public static UUID id(NBTTagCompound profile) {
        return readId(profile);
    }

    /** Four numbers, two long ones or a text. */
    @Nullable
    private static UUID readId(NBTTagCompound profile) {
        if (profile.hasUniqueId("id")) {
            return profile.getUniqueId("id");
        }
        int[] parts = profile.getIntArray("id");
        if (parts.length == 4) {
            return new UUID((long) parts[0] << 32 | parts[1] & 4294967295L, (long) parts[2] << 32 | parts[3] & 4294967295L);
        }
        try {
            return profile.hasKey("id", 8) ? UUID.fromString(profile.getString("id")) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** With only a name or only an id, the rest is asked from the servers of the game. */
    public static boolean isUnknown(NBTTagCompound profile) {
        return !profile.hasKey("properties") && profile.getString("name").isEmpty() != (id(profile) == null);
    }

    public static GameProfile gameProfile(NBTTagCompound profile) {
        String name = profile.getString("name");
        UUID id = id(profile);
        if (id == null) {
            id = name.isEmpty() ? new UUID(0L, 0L) : EntityPlayer.getOfflineUUID(name);
        }
        GameProfile result = new GameProfile(id, name);
        if (profile.getTag("properties") instanceof NBTTagList) {
            NBTTagList list = profile.getTagList("properties", 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound property = list.getCompoundTagAt(i);
                add(result, property.getString("name"), property);
            }
        } else {
            NBTTagCompound map = profile.getCompoundTag("properties");
            for (String key : map.getKeySet()) {
                NBTTagList values = map.getTagList(key, 8);
                for (int i = 0; i < values.tagCount(); i++) {
                    result.getProperties().put(key, new Property(key, values.getStringTagAt(i)));
                }
            }
        }
        return result;
    }

    private static void add(GameProfile profile, String name, NBTTagCompound property) {
        String signature = property.getString("signature");
        profile.getProperties().put(name, signature.isEmpty() ? new Property(name, property.getString("value")) : new Property(name, property.getString("value"), signature));
    }

    /** All the parts but the hidden ones. */
    public static byte layers(NBTTagList hidden) {
        int layers = ALL_LAYERS;
        for (int i = 0; i < hidden.tagCount(); i++) {
            EnumPlayerModelParts part = null;
            for (EnumPlayerModelParts known : EnumPlayerModelParts.values()) {
                part = known.getPartName().equals(hidden.getStringTagAt(i)) ? known : part;
            }
            if (part == null) {
                return ALL_LAYERS;
            }
            layers &= ~part.getPartMask();
        }
        return (byte) layers;
    }

    public static NBTTagList hidden(byte layers) {
        NBTTagList hidden = new NBTTagList();
        for (EnumPlayerModelParts part : EnumPlayerModelParts.values()) {
            if ((layers & part.getPartMask()) == 0) {
                hidden.appendTag(new NBTTagString(part.getPartName()));
            }
        }
        return hidden;
    }
}
