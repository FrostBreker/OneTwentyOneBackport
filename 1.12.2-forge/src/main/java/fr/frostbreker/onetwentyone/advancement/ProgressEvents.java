package fr.frostbreker.onetwentyone.advancement;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.init.ModStructures;
import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Watches the events that give an advancement of 1.21. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ProgressEvents {
    private ProgressEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof EntityPlayerMP player && player.ticksExisted % 20 == 0
                && ModStructures.isInChambers(player.getServerWorld(), player.getPosition())) {
            Progress.grant(player, "adventure/minecraft_trials_edition");
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof BreezeEntity && event.getSource().getTrueSource() instanceof EntityPlayer player
                && event.getSource().getImmediateSource() instanceof BreezeWindCharge) {
            Progress.grant(player, "adventure/blowback");
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (event.getAmount() >= 100.0F && event.getSource().getImmediateSource() instanceof EntityPlayer player && player.getHeldItemMainhand().getItem() instanceof MaceItem) {
            Progress.grant(player, "adventure/overoverkill");
        }
    }
}
