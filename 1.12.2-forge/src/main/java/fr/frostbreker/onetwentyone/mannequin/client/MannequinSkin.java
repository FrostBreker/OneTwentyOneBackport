package fr.frostbreker.onetwentyone.mannequin.client;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import fr.frostbreker.onetwentyone.mannequin.MannequinTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.WeakHashMap;

/** The pictures of a mannequin, and the place of its cape, which stays a little behind. */
final class MannequinSkin {
    private static final Map<Mannequin, MannequinSkin> KNOWN = new WeakHashMap<>();

    private final NBTTagCompound profile;
    ResourceLocation texture;
    @Nullable
    ResourceLocation cape;
    @Nullable
    ResourceLocation elytra;
    boolean slim;
    private int tick = -1;
    private final double[] cloak = new double[3];
    private final double[] oldCloak = new double[3];

    private MannequinSkin(NBTTagCompound profile) {
        this.profile = profile;
        GameProfile player = MannequinTags.gameProfile(profile);
        this.texture = DefaultPlayerSkin.getDefaultSkin(player.getId());
        this.slim = DefaultPlayerSkin.getSkinType(player.getId()).equals("slim");
        if (player.getProperties().containsKey("textures")) {
            this.load(player);
        } else if (MannequinTags.isUnknown(profile)) {
            this.ask(player);
        }
        this.patch();
    }

    static MannequinSkin of(Mannequin mannequin) {
        MannequinSkin skin = KNOWN.get(mannequin);
        NBTTagCompound profile = mannequin.getProfile();
        if (skin == null || !skin.profile.equals(profile)) {
            skin = new MannequinSkin(profile);
            KNOWN.put(mannequin, skin);
        }
        return skin;
    }

    /** The pictures that the profile names win over the ones of the player. */
    private void patch() {
        String body = MannequinTags.picture(this.profile, "texture");
        String back = MannequinTags.picture(this.profile, "cape");
        String wings = MannequinTags.picture(this.profile, "elytra");
        this.texture = body != null ? new ResourceLocation(body) : this.texture;
        this.cape = back != null ? new ResourceLocation(back) : this.cape;
        this.elytra = wings != null ? new ResourceLocation(wings) : this.elytra;
        if (this.profile.hasKey("model")) {
            this.slim = this.profile.getString("model").equals("slim");
        }
    }

    private void ask(GameProfile player) {
        if (!player.getName().isEmpty()) {
            GameProfile named = new GameProfile(null, player.getName());
            HttpUtil.DOWNLOADER_EXECUTOR.execute(() -> {
                GameProfile full = TileEntitySkull.updateGameProfile(named);
                Minecraft.getMinecraft().addScheduledTask(() -> this.load(full));
            });
            return;
        }
        HttpUtil.DOWNLOADER_EXECUTOR.execute(() -> {
            GameProfile full = Minecraft.getMinecraft().getSessionService().fillProfileProperties(new GameProfile(player.getId(), null), true);
            Minecraft.getMinecraft().addScheduledTask(() -> this.load(full));
        });
    }

    private void load(GameProfile player) {
        if (player.getId() == null) {
            return;
        }
        Minecraft.getMinecraft().getSkinManager().loadProfileTextures(player, this::receive, false);
    }

    private void receive(MinecraftProfileTexture.Type type, ResourceLocation place, MinecraftProfileTexture picture) {
        switch (type) {
            case SKIN:
                this.texture = place;
                this.slim = "slim".equals(picture.getMetadata("model"));
                break;
            case CAPE:
                this.cape = place;
                break;
            default:
                this.elytra = place;
        }
        this.patch();
    }

    void follow(Mannequin mannequin) {
        if (mannequin.ticksExisted == this.tick) {
            return;
        }
        this.tick = mannequin.ticksExisted;
        double[] now = {mannequin.posX, mannequin.posY, mannequin.posZ};
        for (int i = 0; i < 3; i++) {
            this.oldCloak[i] = this.cloak[i];
            double way = now[i] - this.cloak[i];
            if (Math.abs(way) > 10.0D) {
                this.cloak[i] = now[i];
                this.oldCloak[i] = now[i];
            } else {
                this.cloak[i] += way * 0.25D;
            }
        }
    }

    double cloak(int axis, float partialTick) {
        return this.oldCloak[axis] + (this.cloak[axis] - this.oldCloak[axis]) * partialTick;
    }
}
