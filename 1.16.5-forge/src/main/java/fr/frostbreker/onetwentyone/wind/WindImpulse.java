package fr.frostbreker.onetwentyone.wind;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.entity.WindCharge;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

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

    static void onExplosion(ServerPlayerEntity player, @Nullable Entity source) {
        if (source instanceof WindCharge) {
            start(player, player.getY());
            player.getPersistentData().getCompound(TAG).putBoolean("wind", true);
        } else {
            player.getPersistentData().remove(TAG);
        }
    }

    /** The mace keeps the lowest height of a chain of hits. */
    public static void onSmash(PlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        start(player, data.contains(TAG) ? Math.min(data.getCompound(TAG).getDouble("y"), player.getY()) : player.getY());
    }

    private static void start(PlayerEntity player, double y) {
        CompoundNBT tag = new CompoundNBT();
        tag.putDouble("y", y);
        tag.putInt("grace", GRACE_TICKS);
        player.getPersistentData().put(TAG, tag);
    }

    public static boolean isActive(PlayerEntity player) {
        return player.getPersistentData().contains(TAG);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        PlayerEntity player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide || !isActive(player)) {
            return;
        }
        CompoundNBT tag = player.getPersistentData().getCompound(TAG);
        if (tag.getBoolean("wind") && player.fallDistance > 0.0F) {
            tag.remove("wind");
            if (player.getY() - tag.getDouble("y") >= 7.0D) {
                Progress.grant(player, "adventure/who_needs_rockets");
            }
        }
        int grace = tag.getInt("grace");
        if (grace > 0) {
            tag.putInt("grace", grace - 1);
        } else if (player.isOnGround() || player.isInWater() || player.onClimbable() || player.isSpectator() || player.isFallFlying() || player.isAutoSpinAttack()) {
            player.getPersistentData().remove(TAG);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof PlayerEntity player) || !isActive(player)) {
            return;
        }
        double from = player.getPersistentData().getCompound(TAG).getDouble("y");
        if (from < player.getY()) {
            event.setCanceled(true);
            return;
        }
        event.setDistance(Math.min(event.getDistance(), (float) (from - player.getY())));
        if (event.getDistance() * event.getDamageMultiplier() > 3.0F) {
            player.getPersistentData().remove(TAG);
        }
    }
}
