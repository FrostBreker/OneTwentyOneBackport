package fr.frostbreker.onetwentyone.advancement;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.init.ModStructures;
import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Watches the events that give an advancement of 1.21. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ProgressEvents {
    private ProgressEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayerEntity player && player.tickCount % 20 == 0
                && ModStructures.isInChambers(player.getLevel(), player.blockPosition())) {
            Progress.grant(player, "adventure/minecraft_trials_edition");
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof BreezeEntity && event.getSource().getEntity() instanceof PlayerEntity player
                && event.getSource().getDirectEntity() instanceof BreezeWindCharge) {
            Progress.grant(player, "adventure/blowback");
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (event.getAmount() >= 100.0F && event.getSource().getDirectEntity() instanceof PlayerEntity player && player.getMainHandItem().getItem() instanceof MaceItem) {
            Progress.grant(player, "adventure/overoverkill");
        }
    }
}
