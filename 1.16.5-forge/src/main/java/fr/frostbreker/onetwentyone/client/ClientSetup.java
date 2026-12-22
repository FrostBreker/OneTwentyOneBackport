package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.ArmadilloModel;
import fr.frostbreker.onetwentyone.client.model.BreezeModel;
import fr.frostbreker.onetwentyone.client.renderer.WolfArmorLayer;
import fr.frostbreker.onetwentyone.client.screen.CrafterScreen;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpriteRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static final ResourceLocation BREEZE_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/breeze/breeze.png");
    private static final ResourceLocation BOGGED_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/skeleton/bogged.png");
    private static final ResourceLocation ARMADILLO_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/armadillo.png");

    private ClientSetup() {}

    @SuppressWarnings("unchecked")
    /** Stitch the modded banner pattern textures into the banner and shield atlases. */
    @SubscribeEvent
    public static void onTextureStitch(net.minecraftforge.client.event.TextureStitchEvent.Pre event) {
        for (net.minecraft.tileentity.BannerPattern p : new net.minecraft.tileentity.BannerPattern[]{
                fr.frostbreker.onetwentyone.init.ModBannerPatterns.FLOW, fr.frostbreker.onetwentyone.init.ModBannerPatterns.GUSTER}) {
            if (event.getMap().location().equals(net.minecraft.client.renderer.Atlases.BANNER_SHEET)) {
                event.addSprite(p.location(true));
            } else if (event.getMap().location().equals(net.minecraft.client.renderer.Atlases.SHIELD_SHEET)) {
                event.addSprite(p.location(false));
            }
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // The renderers must be known before the entity renderer manager loads them, so not in enqueueWork.
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntityRenderer(fr.frostbreker.onetwentyone.init.ModBlockEntities.VAULT.get(),
                fr.frostbreker.onetwentyone.client.renderer.VaultRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.WIND_CHARGE.get(),
                manager -> new SpriteRenderer<>(manager, Minecraft.getInstance().getItemRenderer()));

        RenderingRegistry.registerEntityRenderingHandler(ModEntities.BREEZE.get(),
                manager -> new MobRenderer<BreezeEntity, BreezeModel>(manager, new BreezeModel(), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(BreezeEntity entity) { return BREEZE_TEX; }
                });

        RenderingRegistry.registerEntityRenderingHandler(ModEntities.BOGGED.get(),
                manager -> new SkeletonRenderer(manager) {
                    @Override
                    public ResourceLocation getTextureLocation(AbstractSkeletonEntity entity) { return BOGGED_TEX; }
                });

        RenderingRegistry.registerEntityRenderingHandler(ModEntities.ARMADILLO.get(),
                manager -> new MobRenderer<ArmadilloEntity, ArmadilloModel>(manager, new ArmadilloModel(), 0.45F) {
                    @Override
                    public ResourceLocation getTextureLocation(ArmadilloEntity entity) { return ARMADILLO_TEX; }
                });

        event.enqueueWork(() -> {
            ScreenManager.register(ModMenuTypes.CRAFTER.get(), CrafterScreen::new);

            for (RegistryObject<Block> b : new RegistryObject[]{
                    ModBlocks.COPPER_GRATE, ModBlocks.EXPOSED_COPPER_GRATE, ModBlocks.WEATHERED_COPPER_GRATE, ModBlocks.OXIDIZED_COPPER_GRATE,
                    ModBlocks.WAXED_COPPER_GRATE, ModBlocks.WAXED_EXPOSED_COPPER_GRATE, ModBlocks.WAXED_WEATHERED_COPPER_GRATE, ModBlocks.WAXED_OXIDIZED_COPPER_GRATE,
                    ModBlocks.COPPER_DOOR, ModBlocks.EXPOSED_COPPER_DOOR, ModBlocks.WEATHERED_COPPER_DOOR, ModBlocks.OXIDIZED_COPPER_DOOR,
                    ModBlocks.WAXED_COPPER_DOOR, ModBlocks.WAXED_EXPOSED_COPPER_DOOR, ModBlocks.WAXED_WEATHERED_COPPER_DOOR, ModBlocks.WAXED_OXIDIZED_COPPER_DOOR,
                    ModBlocks.COPPER_TRAPDOOR, ModBlocks.EXPOSED_COPPER_TRAPDOOR, ModBlocks.WEATHERED_COPPER_TRAPDOOR, ModBlocks.OXIDIZED_COPPER_TRAPDOOR,
                    ModBlocks.WAXED_COPPER_TRAPDOOR, ModBlocks.WAXED_EXPOSED_COPPER_TRAPDOOR, ModBlocks.WAXED_WEATHERED_COPPER_TRAPDOOR, ModBlocks.WAXED_OXIDIZED_COPPER_TRAPDOOR,
                    ModBlocks.TRIAL_SPAWNER, ModBlocks.VAULT
            }) {
                RenderTypeLookup.setRenderLayer(b.get(), RenderType.cutout());
            }

            EntityRenderer<?> wolfRenderer = Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(EntityType.WOLF);
            if (wolfRenderer instanceof WolfRenderer) {
                ((WolfRenderer) wolfRenderer).addLayer(new WolfArmorLayer((WolfRenderer) wolfRenderer));
            }
        });
    }

    @SubscribeEvent
    public static void onRegisterItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().register((stack, tintIndex) -> {
            if (tintIndex > 0 && stack.getItem() instanceof IDyeableArmorItem) {
                IDyeableArmorItem dyeable = (IDyeableArmorItem) stack.getItem();
                return dyeable.hasCustomColor(stack) ? dyeable.getColor(stack) : -1;
            }
            return -1;
        }, ModItems.WOLF_ARMOR.get());
    }
}
