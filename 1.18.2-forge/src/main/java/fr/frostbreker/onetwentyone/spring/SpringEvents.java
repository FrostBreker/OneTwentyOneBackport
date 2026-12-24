package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.SpawnRules;
import fr.frostbreker.onetwentyone.network.ClimateSyncPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Siblings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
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
        if (ClimateAnimal.isFarmAnimal(event.getTarget()) && event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.sendTo(player, new ClimateSyncPacket(event.getTarget().getId(), ClimateAnimal.get(event.getTarget())));
        }
    }

    /** Called once all mobs are registered. Camels of the desert stand on sand. */
    public static void registerSpawnRules() {
        if (!ForgeRegistries.ENTITIES.containsKey(Siblings.CAMEL)) {
            return;
        }
        @SuppressWarnings("unchecked")
        EntityType<Mob> camel = (EntityType<Mob>) ForgeRegistries.ENTITIES.getValue(Siblings.CAMEL);
        SpawnRules.register(camel, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(SpringToLife.CAMELS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8);
    }
}
