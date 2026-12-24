package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.compat.model.EntityRenderersEvent;
import fr.frostbreker.onetwentyone.compat.model.LayerModels;
import fr.frostbreker.onetwentyone.mounts.CamelHusk;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** The client side of {@link MountsOfMayhem}. */
public final class MountsClient {
    private MountsClient() {
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Setup {
        private Setup() {
        }

        @SubscribeEvent
        public static void onSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ScreenManager.register(MountsOfMayhem.NAUTILUS_MENU.get(), NautilusScreen::new));
        }

        @SubscribeEvent
        public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(CamelModel.LAYER_LOCATION, CamelModel::createBodyLayer);
            event.registerLayerDefinition(ParchedModel.LAYER, ParchedModel::createLayer);
            event.registerLayerDefinition(NautilusModel.ADULT, NautilusModel::createAdult);
            event.registerLayerDefinition(NautilusModel.BABY, NautilusModel::createBaby);
            event.registerLayerDefinition(NautilusModel.ARMOR, NautilusModel::createArmor);
            event.registerLayerDefinition(NautilusModel.SADDLE, NautilusModel::createSaddle);
            event.registerLayerDefinition(NautilusModel.CORAL, NautilusModel::createCoral);
        }

        @SubscribeEvent
        public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(MountsOfMayhem.CAMEL_HUSK.get(), CamelHuskRenderer::new);
            event.registerEntityRenderer(MountsOfMayhem.PARCHED.get(), ParchedRenderer::new);
            event.registerEntityRenderer(MountsOfMayhem.NAUTILUS.get(), NautilusRenderer::new);
            event.registerEntityRenderer(MountsOfMayhem.ZOMBIE_NAUTILUS.get(), NautilusRenderer::new);
        }
    }

    private static final class CamelHuskRenderer extends MobRenderer<CamelHusk, CamelModel> {
        private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/camel/camel_husk.png");

        private CamelHuskRenderer(EntityRendererProvider.Context context) {
            super(context.getEntityRenderDispatcher(), new CamelModel(context.bakeLayer(CamelModel.LAYER_LOCATION)), 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(CamelHusk camel) {
            return TEXTURE;
        }
    }

    private static final class ParchedRenderer extends SkeletonRenderer {
        private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/skeleton/parched.png");

        private ParchedRenderer(EntityRendererProvider.Context context) {
            super(context.getEntityRenderDispatcher());
            this.model = LayerModels.skeleton(context.bakeLayer(ParchedModel.LAYER));
        }

        @Override
        public ResourceLocation getTextureLocation(AbstractSkeletonEntity skeleton) {
            return TEXTURE;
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
                if (vehicle != last && vehicle instanceof AbstractNautilus nautilus) {
                    Minecraft.getInstance().getSoundManager().play(new NautilusRidingSound(player, nautilus));
                }
                last = vehicle;
            }
        }
    }
}
