package fr.frostbreker.onetwentyone.advancement;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.entity.BreezeWindCharge;
import fr.frostbreker.onetwentyone.item.MaceItem;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Watches the events that give an advancement of 1.21. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ProgressEvents {
    private static final ResourceKey<ConfiguredStructureFeature<?, ?>> TRIAL_CHAMBERS = ResourceKey.create(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, OneTwentyOneMod.id("trial_chambers"));

    private ProgressEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.tickCount % 20 == 0
                && player.getLevel().structureFeatureManager().getStructureWithPieceAt(player.blockPosition(), TRIAL_CHAMBERS).isValid()) {
            Progress.grant(player, "adventure/minecraft_trials_edition");
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof BreezeEntity && event.getSource().getEntity() instanceof Player player
                && event.getSource().getDirectEntity() instanceof BreezeWindCharge) {
            Progress.grant(player, "adventure/blowback");
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (event.getAmount() >= 100.0F && event.getSource().getDirectEntity() instanceof Player player && player.getMainHandItem().getItem() instanceof MaceItem) {
            Progress.grant(player, "adventure/overoverkill");
        }
    }
}
