package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.SpawnRules;
import fr.frostbreker.onetwentyone.network.ClimateSyncPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Siblings;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class SpringEvents {
    private SpringEvents() {
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (ClimateAnimal.isFarmAnimal(event.getTarget()) && event.getEntity() instanceof ServerPlayerEntity player) {
            ModNetwork.sendTo(player, new ClimateSyncPacket(event.getTarget().getId(), ClimateAnimal.get(event.getTarget())));
        }
    }

    /** Called once all mobs are registered. Camels of the desert stand on sand. */
    public static void registerSpawnRules() {
        if (!ForgeRegistries.ENTITIES.containsKey(Siblings.CAMEL)) {
            return;
        }
        @SuppressWarnings("unchecked")
        EntityType<MobEntity> camel = (EntityType<MobEntity>) ForgeRegistries.ENTITIES.getValue(Siblings.CAMEL);
        SpawnRules.register(camel, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(SpringToLife.CAMELS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8);
    }
}
