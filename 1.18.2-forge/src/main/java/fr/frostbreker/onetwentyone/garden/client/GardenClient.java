package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.Sheets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class GardenClient {
    private GardenClient() {
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Setup {
        private Setup() {
        }

        @SubscribeEvent
        public static void onSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> Sheets.addWoodType(PaleGarden.WOOD_TYPE));
        }

        @SubscribeEvent
        public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(CreakingModel.LAYER, CreakingModel::createLayer);
            event.registerLayerDefinition(HangingSignRenderer.LAYER, HangingSignRenderer::createLayer);
            event.registerLayerDefinition(PaleOakBoatRenderer.CHEST_BOAT, ChestBoatModel::createChestBoatLayer);
        }

        @SubscribeEvent
        public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PaleGarden.CREAKING.get(), CreakingRenderer::new);
            event.registerBlockEntityRenderer(PaleGarden.HANGING_SIGN_ENTITY.get(), HangingSignRenderer::new);
            event.registerEntityRenderer(PaleGarden.PALE_OAK_BOAT_ENTITY.get(), context -> new PaleOakBoatRenderer(context, false));
            event.registerEntityRenderer(PaleGarden.PALE_OAK_CHEST_BOAT_ENTITY.get(), context -> new PaleOakBoatRenderer(context, true));
        }

        @SubscribeEvent
        public static void onParticles(ParticleFactoryRegisterEvent event) {
            Minecraft.getInstance().particleEngine.register(ModParticles.PALE_OAK_LEAVES.get(), sprites -> (type, level, x, y, z, xd, yd, zd) -> new FallingLeavesParticle(level, x, y, z, sprites));
            Minecraft.getInstance().particleEngine.register(ModParticles.TRAIL.get(), sprites -> (option, level, x, y, z, xd, yd, zd) -> new TrailParticle(level, x, y, z, xd, yd, zd, option, sprites));
            Minecraft.getInstance().particleEngine.register(ModParticles.BLOCK_CRUMBLE.get(), (option, level, x, y, z, xd, yd, zd) -> {
                Particle particle = new TerrainParticle.Provider().createParticle(option, level, x, y, z, xd, yd, zd);
                if (particle != null) {
                    particle.setParticleSpeed(0.0D, 0.0D, 0.0D);
                    particle.setLifetime(level.random.nextInt(10) + 1);
                }
                return particle;
            });
        }
    }

    /** No music in the pale garden. */
    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
    public static final class Silence {
        private Silence() {
        }

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            Minecraft minecraft = Minecraft.getInstance();
            if (event.phase == TickEvent.Phase.START && minecraft.level != null && minecraft.player != null && minecraft.player.tickCount % 20 == 0
                    && minecraft.level.getBiome(minecraft.player.blockPosition()).is(PaleGarden.BIOME)) {
                minecraft.getMusicManager().stopPlaying();
            }
        }
    }
}
