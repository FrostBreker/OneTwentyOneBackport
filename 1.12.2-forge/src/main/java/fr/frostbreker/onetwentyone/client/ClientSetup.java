package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.EntityArmadillo;
import fr.frostbreker.onetwentyone.entity.EntityBogged;
import fr.frostbreker.onetwentyone.entity.EntityBreeze;
import fr.frostbreker.onetwentyone.entity.EntityWindCharge;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderSkeleton;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class ClientSetup {
    private static final ResourceLocation BREEZE_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/breeze/breeze.png");
    private static final ResourceLocation BOGGED_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/skeleton/bogged.png");
    private static final ResourceLocation ARMADILLO_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/armadillo.png");

    private ClientSetup() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Block b : ModBlocks.ALL_BLOCKS) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(b), 0, new ModelResourceLocation(b.getRegistryName(), "inventory"));
        }
        for (Item i : ModItems.ALL_ITEMS) {
            ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
        }

        RenderingRegistry.registerEntityRenderingHandler(EntityWindCharge.class,
                manager -> new RenderSnowball<>(manager, ModItems.WIND_CHARGE, Minecraft.getMinecraft().getRenderItem()));
        RenderingRegistry.registerEntityRenderingHandler(EntityBreeze.class,
                manager -> new RenderLiving<EntityBreeze>(manager, new ModelBreeze(), 0.5F) {
                    @Override protected ResourceLocation getEntityTexture(EntityBreeze entity) { return BREEZE_TEX; }
                });
        RenderingRegistry.registerEntityRenderingHandler(EntityBogged.class,
                manager -> new RenderSkeleton(manager) {
                    @Override protected ResourceLocation getEntityTexture(AbstractSkeleton entity) { return BOGGED_TEX; }
                });
        RenderingRegistry.registerEntityRenderingHandler(EntityArmadillo.class,
                manager -> new RenderLiving<EntityArmadillo>(manager, new ModelArmadillo(), 0.45F) {
                    @Override protected ResourceLocation getEntityTexture(EntityArmadillo entity) { return ARMADILLO_TEX; }
                });
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                fr.frostbreker.onetwentyone.block.tile.TileEntityVault.class, new TileEntityVaultRenderer());
    }
}
