package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.ArmadilloModel;
import fr.frostbreker.onetwentyone.client.model.BatModel;
import fr.frostbreker.onetwentyone.client.model.BoggedModel;
import fr.frostbreker.onetwentyone.client.model.BreezeModel;
import fr.frostbreker.onetwentyone.client.model.WindChargeModel;
import fr.frostbreker.onetwentyone.client.renderer.ArmadilloRenderer;
import fr.frostbreker.onetwentyone.client.renderer.BatRenderer;
import fr.frostbreker.onetwentyone.client.renderer.BoggedRenderer;
import fr.frostbreker.onetwentyone.client.renderer.BreezeRenderer;
import fr.frostbreker.onetwentyone.client.renderer.OminousItemSpawnerRenderer;
import fr.frostbreker.onetwentyone.client.renderer.TrialSpawnerRenderer;
import fr.frostbreker.onetwentyone.client.renderer.VaultRenderer;
import fr.frostbreker.onetwentyone.client.renderer.WindChargeRenderer;
import fr.frostbreker.onetwentyone.client.renderer.WolfArmorLayer;
import fr.frostbreker.onetwentyone.client.screen.CrafterScreen;
import fr.frostbreker.onetwentyone.compat.model.EntityRenderersEvent;
import fr.frostbreker.onetwentyone.init.ModBannerPatterns;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import fr.frostbreker.onetwentyone.mannequin.client.MannequinRenderer;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.Atlases;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.entity.EntityType;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.tileentity.BannerPattern;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ScreenManager.register(ModMenuTypes.CRAFTER.get(), CrafterScreen::new);
            BlockLayers.register();
        });
    }

    /**
     * Atlases builds its banner/shield material maps once from the enum: add the modded patterns
     * and stitch their textures into the banner and shield atlases.
     */
    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        for (BannerPattern p : J8.listOf(ModBannerPatterns.FLOW, ModBannerPatterns.GUSTER)) {
            if (event.getMap().location().equals(Atlases.BANNER_SHEET)) {
                event.addSprite(p.location(true));
            } else if (event.getMap().location().equals(Atlases.SHIELD_SHEET)) {
                event.addSprite(p.location(false));
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ArmadilloModel.LAYER_LOCATION, ArmadilloModel::createBodyLayer);
        event.registerLayerDefinition(BoggedModel.LAYER_LOCATION, BoggedModel::createBodyLayer);
        event.registerLayerDefinition(BatModel.LAYER_LOCATION, BatModel::createBodyLayer);
        event.registerLayerDefinition(WolfArmorLayer.LAYER_LOCATION, WolfArmorLayer::createLayer);
        event.registerLayerDefinition(BreezeModel.LAYER_LOCATION, BreezeModel::createBodyLayer);
        event.registerLayerDefinition(WindChargeModel.LAYER_LOCATION, WindChargeModel::createBodyLayer);
        event.registerLayerDefinition(BreezeModel.WIND_LAYER_LOCATION, BreezeModel::createWindLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WIND_CHARGE.get(), WindChargeRenderer::new);
        event.registerEntityRenderer(ModEntities.BREEZE_WIND_CHARGE.get(), WindChargeRenderer::new);
        event.registerEntityRenderer(ModEntities.OMINOUS_ITEM_SPAWNER.get(), OminousItemSpawnerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.VAULT.get(), VaultRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TRIAL_SPAWNER.get(), TrialSpawnerRenderer::new);
        event.registerEntityRenderer(ModEntities.BREEZE.get(), BreezeRenderer::new);
        event.registerEntityRenderer(ModEntities.BOGGED.get(), BoggedRenderer::new);
        event.registerEntityRenderer(ModEntities.ARMADILLO.get(), ArmadilloRenderer::new);
        event.registerEntityRenderer(ModEntities.MANNEQUIN.get(), MannequinRenderer::new);
        event.registerEntityRenderer(EntityType.BAT, BatRenderer::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        EntityRenderer<?> wolfRenderer = event.getRenderer(EntityType.WOLF);
        if (wolfRenderer instanceof WolfRenderer wr) {
            wr.addLayer(new WolfArmorLayer(wr, event.getEntityModels()));
        }
    }

    @SubscribeEvent
    public static void onRegisterItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().register((stack, tintIndex) -> {
            if (tintIndex > 0 && stack.getItem() instanceof IDyeableArmorItem dyeable) {
                return dyeable.hasCustomColor(stack) ? dyeable.getColor(stack) : -1;
            }
            return -1;
        }, ModItems.WOLF_ARMOR.get());
    }
}
