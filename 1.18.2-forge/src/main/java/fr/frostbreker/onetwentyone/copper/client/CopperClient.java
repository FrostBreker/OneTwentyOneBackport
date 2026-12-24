package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CopperClient {
    private CopperClient() {
    }

    @SubscribeEvent
    public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (CopperStatueBlock.Pose pose : CopperStatueBlock.Pose.values()) {
            event.registerLayerDefinition(GolemShapes.layer(pose), () -> GolemShapes.create(pose));
        }
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CopperAge.COPPER_GOLEM.get(), CopperGolemRenderer::new);
        event.registerBlockEntityRenderer(CopperAge.STATUE_ENTITY.get(), StatueRenderer::new);
        event.registerBlockEntityRenderer(CopperAge.SHELF_ENTITY.get(), ShelfRenderer::new);
    }

    @SubscribeEvent
    public static void onParticles(ParticleFactoryRegisterEvent event) {
        Minecraft.getInstance().particleEngine.register(ModParticles.COPPER_FIRE_FLAME.get(), FlameParticle.Provider::new);
    }

    @SubscribeEvent
    public static void onReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(CopperItemRenderer.get());
    }

    /** Only the textures that are named here get into the sheet of the chests. */
    @SubscribeEvent
    public static void onChestSheet(TextureStitchEvent.Pre event) {
        if (event.getAtlas().location().equals(Sheets.CHEST_SHEET)) {
            for (WeatherState age : WeatherState.values()) {
                for (ChestType type : ChestType.values()) {
                    event.addSprite(chestTexture(age, type).texture());
                }
            }
        }
    }

    public static Material chestTexture(WeatherState age, ChestType type) {
        String name = "copper" + (age == WeatherState.UNAFFECTED ? "" : "_" + age.name().toLowerCase(Locale.ROOT)) + (type == ChestType.SINGLE ? "" : "_" + type.getSerializedName());
        return new Material(Sheets.CHEST_SHEET, OneTwentyOneMod.id("entity/chest/" + name));
    }
}
