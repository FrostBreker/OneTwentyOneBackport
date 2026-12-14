package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.ArmadilloModel;
import fr.frostbreker.onetwentyone.client.model.BreezeModel;
import fr.frostbreker.onetwentyone.client.renderer.BoggedRenderer;
import fr.frostbreker.onetwentyone.client.renderer.BreezeRenderer;
import fr.frostbreker.onetwentyone.client.renderer.WolfArmorLayer;
import fr.frostbreker.onetwentyone.client.screen.CrafterScreen;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static final ResourceLocation ARMADILLO_TEXTURE = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/armadillo.png");

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.CRAFTER.get(), CrafterScreen::new);
            for (RegistryObject<Block> b : new RegistryObject[]{
                    ModBlocks.COPPER_GRATE, ModBlocks.EXPOSED_COPPER_GRATE, ModBlocks.WEATHERED_COPPER_GRATE, ModBlocks.OXIDIZED_COPPER_GRATE,
                    ModBlocks.WAXED_COPPER_GRATE, ModBlocks.WAXED_EXPOSED_COPPER_GRATE, ModBlocks.WAXED_WEATHERED_COPPER_GRATE, ModBlocks.WAXED_OXIDIZED_COPPER_GRATE,
                    ModBlocks.COPPER_DOOR, ModBlocks.EXPOSED_COPPER_DOOR, ModBlocks.WEATHERED_COPPER_DOOR, ModBlocks.OXIDIZED_COPPER_DOOR,
                    ModBlocks.WAXED_COPPER_DOOR, ModBlocks.WAXED_EXPOSED_COPPER_DOOR, ModBlocks.WAXED_WEATHERED_COPPER_DOOR, ModBlocks.WAXED_OXIDIZED_COPPER_DOOR,
                    ModBlocks.COPPER_TRAPDOOR, ModBlocks.EXPOSED_COPPER_TRAPDOOR, ModBlocks.WEATHERED_COPPER_TRAPDOOR, ModBlocks.OXIDIZED_COPPER_TRAPDOOR,
                    ModBlocks.WAXED_COPPER_TRAPDOOR, ModBlocks.WAXED_EXPOSED_COPPER_TRAPDOOR, ModBlocks.WAXED_WEATHERED_COPPER_TRAPDOOR, ModBlocks.WAXED_OXIDIZED_COPPER_TRAPDOOR,
                    ModBlocks.TRIAL_SPAWNER, ModBlocks.VAULT
            }) {
                ItemBlockRenderTypes.setRenderLayer(b.get(), RenderType.cutout());
            }
        });
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ArmadilloModel.LAYER_LOCATION, ArmadilloModel::createBodyLayer);
        event.registerLayerDefinition(BreezeModel.LAYER_LOCATION, BreezeModel::createBodyLayer);
        event.registerLayerDefinition(BreezeModel.WIND_LAYER_LOCATION, BreezeModel::createWindLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WIND_CHARGE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BREEZE.get(), BreezeRenderer::new);
        event.registerEntityRenderer(ModEntities.BOGGED.get(), BoggedRenderer::new);
        event.registerEntityRenderer(ModEntities.ARMADILLO.get(), ctx ->
                new MobRenderer<ArmadilloEntity, ArmadilloModel>(ctx, new ArmadilloModel(ctx.bakeLayer(ArmadilloModel.LAYER_LOCATION)), 0.45F) {
                    @Override
                    public ResourceLocation getTextureLocation(ArmadilloEntity entity) {
                        return ARMADILLO_TEXTURE;
                    }
                });
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        EntityRenderer<?> wolfRenderer = Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(EntityType.WOLF);
        if (wolfRenderer instanceof WolfRenderer wr) {
            wr.addLayer(new WolfArmorLayer(wr, event.getEntityModels()));
        }
    }

    @SubscribeEvent
    public static void onRegisterItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().register((stack, tintIndex) -> {
            if (tintIndex > 0 && stack.getItem() instanceof DyeableLeatherItem dyeable) {
                return dyeable.hasCustomColor(stack) ? dyeable.getColor(stack) : -1;
            }
            return -1;
        }, ModItems.WOLF_ARMOR.get());
    }
}
