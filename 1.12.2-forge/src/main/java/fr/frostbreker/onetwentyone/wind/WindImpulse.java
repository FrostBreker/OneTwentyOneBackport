package fr.frostbreker.onetwentyone.wind;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.entity.WindCharge;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.annotation.Nullable;

/**
 * A player whom their own wind charge or a smash attack threw up falls only from the height where it happened. The height
 * is forgotten when the player stands again, but not in the first two seconds.
 */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class WindImpulse {
    private static final String TAG = "onetwentyone_impulse";
    private static final int GRACE_TICKS = 40;

    private WindImpulse() {
    }

    static void onExplosion(EntityPlayerMP player, @Nullable Entity source) {
        if (source instanceof WindCharge) {
            start(player, player.posY);
            player.getEntityData().getCompoundTag(TAG).setBoolean("wind", true);
        } else {
            player.getEntityData().removeTag(TAG);
        }
    }

    /** The mace keeps the lowest height of a chain of hits. */
    public static void onSmash(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        start(player, data.hasKey(TAG) ? Math.min(data.getCompoundTag(TAG).getDouble("y"), player.posY) : player.posY);
    }

    private static void start(EntityPlayer player, double y) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setDouble("y", y);
        tag.setInteger("grace", GRACE_TICKS);
        player.getEntityData().setTag(TAG, tag);
    }

    public static boolean isActive(EntityPlayer player) {
        return player.getEntityData().hasKey(TAG);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.world.isRemote || !isActive(player)) {
            return;
        }
        NBTTagCompound tag = player.getEntityData().getCompoundTag(TAG);
        if (tag.getBoolean("wind") && player.fallDistance > 0.0F) {
            tag.removeTag("wind");
            if (player.posY - tag.getDouble("y") >= 7.0D) {
                Progress.grant(player, "adventure/who_needs_rockets");
            }
        }
        int grace = tag.getInteger("grace");
        if (grace > 0) {
            tag.setInteger("grace", grace - 1);
        } else if (player.onGround || player.isInWater() || player.isOnLadder() || player.isSpectator() || player.isElytraFlying()) {
            player.getEntityData().removeTag(TAG);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof EntityPlayer player) || !isActive(player)) {
            return;
        }
        double from = player.getEntityData().getCompoundTag(TAG).getDouble("y");
        if (from < player.posY) {
            event.setCanceled(true);
            return;
        }
        event.setDistance(Math.min(event.getDistance(), (float) (from - player.posY)));
        if (event.getDistance() * event.getDamageMultiplier() > 3.0F) {
            player.getEntityData().removeTag(TAG);
        }
    }
}
