package fr.frostbreker.onetwentyone.ghast.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.compat.model.EntityRenderersEvent;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class GhastClient {
    private GhastClient() {
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Setup {
        private Setup() {
        }

        @SubscribeEvent
        public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(HappyGhastModel.ADULT, () -> HappyGhastModel.createLayer(false, CubeDeformation.NONE));
            event.registerLayerDefinition(HappyGhastModel.BABY, () -> HappyGhastModel.createLayer(true, CubeDeformation.NONE));
            event.registerLayerDefinition(HappyGhastModel.ADULT_ROPES, () -> HappyGhastModel.createLayer(false, HappyGhastModel.ROPES));
            event.registerLayerDefinition(HappyGhastModel.BABY_ROPES, () -> HappyGhastModel.createLayer(true, HappyGhastModel.ROPES));
            event.registerLayerDefinition(HarnessModel.LAYER, HarnessModel::createLayer);
        }

        @SubscribeEvent
        public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ChaseTheSkies.HAPPY_GHAST.get(), HappyGhastRenderer::new);
        }
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
    public static final class Riding {
        private static Entity last;

        private Riding() {
        }

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            ClientPlayerEntity player = Minecraft.getInstance().player;
            if (event.phase == TickEvent.Phase.END) {
                Entity vehicle = player == null ? null : player.getVehicle();
                if (vehicle != last && vehicle instanceof HappyGhast ghast) {
                    Minecraft.getInstance().getSoundManager().play(new GhastRidingSound(player, ghast));
                }
                last = vehicle;
            }
        }
    }
}
