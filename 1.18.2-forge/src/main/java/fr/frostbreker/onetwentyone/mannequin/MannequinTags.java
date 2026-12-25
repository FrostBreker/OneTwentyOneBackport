package fr.frostbreker.onetwentyone.mannequin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;

import javax.annotation.Nullable;
import java.util.UUID;

/** Reads and writes the data of a mannequin the way the game does since 1.21.9. */
public final class MannequinTags {
    public static final byte ALL_LAYERS = 127;
    private static final Pose[] POSES = {Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING, Pose.FALL_FLYING, Pose.SLEEPING};

    private MannequinTags() {
    }

    /** The profile is a name alone, or a name, an id, properties and pictures. */
    public static CompoundTag profile(@Nullable Tag tag) {
        CompoundTag profile = new CompoundTag();
        if (tag instanceof StringTag) {
            profile.putString("name", tag.getAsString());
        } else if (tag instanceof CompoundTag) {
            CompoundTag given = (CompoundTag) tag;
            for (String key : new String[]{"name", "id", "properties", "texture", "cape", "elytra", "model"}) {
                if (given.contains(key)) {
                    profile.put(key, given.get(key).copy());
                }
            }
        }
        return profile;
    }

    /** The picture of a player with this path, or null. */
    @Nullable
    public static String picture(CompoundTag profile, String key) {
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
    public static UUID id(CompoundTag profile) {
        return profile.hasUUID("id") ? profile.getUUID("id") : null;
    }

    /** With only a name or only an id, the rest is asked from the servers of the game. */
    public static boolean isUnknown(CompoundTag profile) {
        return !profile.contains("properties") && profile.getString("name").isEmpty() != (id(profile) == null);
    }

    public static GameProfile gameProfile(CompoundTag profile) {
        String name = profile.getString("name");
        UUID id = id(profile);
        if (id == null) {
            id = name.isEmpty() ? new UUID(0L, 0L) : Player.createPlayerUUID(name);
        }
        GameProfile result = new GameProfile(id, name);
        if (profile.get("properties") instanceof ListTag) {
            ListTag list = profile.getList("properties", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag property = list.getCompound(i);
                add(result, property.getString("name"), property);
            }
        } else {
            CompoundTag map = profile.getCompound("properties");
            for (String key : map.getAllKeys()) {
                ListTag values = map.getList(key, Tag.TAG_STRING);
                for (int i = 0; i < values.size(); i++) {
                    result.getProperties().put(key, new Property(key, values.getString(i)));
                }
            }
        }
        return result;
    }

    private static void add(GameProfile profile, String name, CompoundTag property) {
        String signature = property.getString("signature");
        profile.getProperties().put(name, signature.isEmpty() ? new Property(name, property.getString("value")) : new Property(name, property.getString("value"), signature));
    }

    /** All the parts but the hidden ones. */
    public static byte layers(ListTag hidden) {
        int layers = ALL_LAYERS;
        for (int i = 0; i < hidden.size(); i++) {
            PlayerModelPart part = null;
            for (PlayerModelPart known : PlayerModelPart.values()) {
                part = known.getId().equals(hidden.getString(i)) ? known : part;
            }
            if (part == null) {
                return ALL_LAYERS;
            }
            layers &= ~part.getMask();
        }
        return (byte) layers;
    }

    public static ListTag hidden(byte layers) {
        ListTag hidden = new ListTag();
        for (PlayerModelPart part : PlayerModelPart.values()) {
            if ((layers & part.getMask()) == 0) {
                hidden.add(StringTag.valueOf(part.getId()));
            }
        }
        return hidden;
    }

    private static String name(Pose pose) {
        return pose == Pose.FALL_FLYING ? "fall_flying" : pose.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Only five poses are allowed. */
    public static Pose pose(String name) {
        for (Pose pose : POSES) {
            if (name(pose).equals(name)) {
                return pose;
            }
        }
        return Pose.STANDING;
    }

    public static String poseName(Pose pose) {
        return name(pose(name(pose)));
    }
}
