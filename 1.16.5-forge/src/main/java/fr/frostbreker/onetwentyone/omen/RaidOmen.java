package fr.frostbreker.onetwentyone.omen;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEffects;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.raid.Raid;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Bad Omen does not start the raid at once in a village: it becomes Raid Omen, which leaves half a minute to prepare or to
 * drink milk. The raid then comes to the place where the omen changed.
 */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class RaidOmen {
    private static final String PLACE = "onetwentyone_raid_omen_position";
    private static final int WARNING_TICKS = 600;

    private static BlockPos raidPlace;

    private RaidOmen() {
    }

    /** The place of the raid that an omen starts right now, or null. */
    public static BlockPos raidPlace() {
        return raidPlace;
    }

    /** @return true when the raid of the game must not start now */
    public static boolean delay(ServerPlayerEntity player) {
        EffectInstance omen = player.getEffect(Effects.BAD_OMEN);
        if (raidPlace != null || omen == null) {
            return false;
        }
        Raid raid = player.getLevel().getRaidAt(player.blockPosition());
        if (raid == null || raid.getBadOmenLevel() < raid.getMaxBadOmenLevel()) {
            player.removeEffect(Effects.BAD_OMEN);
            player.addEffect(new EffectInstance(ModEffects.RAID_OMEN.get(), WARNING_TICKS, omen.getAmplifier()));
            player.getPersistentData().put(PLACE, NBTUtil.writeBlockPos(player.blockPosition()));
        }
        return true;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayerEntity player) || player.isSpectator()) {
            return;
        }
        EffectInstance omen = player.getEffect(ModEffects.RAID_OMEN.get());
        CompoundNBT data = player.getPersistentData();
        if (omen == null || omen.getDuration() > 1 || !data.contains(PLACE)) {
            return;
        }
        raidPlace = NBTUtil.readBlockPos(data.getCompound(PLACE));
        data.remove(PLACE);
        try {
            // The raid counts the level of Bad Omen.
            player.removeEffect(ModEffects.RAID_OMEN.get());
            player.addEffect(new EffectInstance(Effects.BAD_OMEN, 20, omen.getAmplifier(), false, false, true));
            player.getLevel().getRaids().createOrExtendRaid(player);
            player.removeEffect(Effects.BAD_OMEN);
        } finally {
            raidPlace = null;
        }
    }
}
