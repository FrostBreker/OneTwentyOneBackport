package fr.frostbreker.onetwentyone.bundle.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleView;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ForgeModelBakery;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BundleClient {
    private BundleClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MinecraftForgeClient.registerTooltipComponentFactory(BundleView.class, BundleTooltip::new));
    }

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        addOpenModels(Items.BUNDLE);
        for (RegistryObject<Item> bundle : Bundles.DYED.values()) {
            addOpenModels(bundle.get());
        }
    }

    private static void addOpenModels(Item bundle) {
        ForgeModelBakery.addSpecialModel(Bundles.openModel(bundle, true));
        ForgeModelBakery.addSpecialModel(Bundles.openModel(bundle, false));
    }

    /** The back of the open bundle, the item that peeps out of it, its front. */
    public static void drawOpen(GuiGraphics graphics, ItemStack bundle, ItemStack chosen, int x, int y) {
        drawPart(graphics, bundle, x, y, true);
        graphics.renderItem(chosen, x, y);
        drawPart(graphics, bundle, x, y, false);
    }

    private static void drawPart(GuiGraphics graphics, ItemStack bundle, int x, int y, boolean back) {
        Minecraft minecraft = Minecraft.getInstance();
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + 8.0F, y + 8.0F, 150.0F + graphics.depth());
        pose.scale(16.0F, -16.0F, 16.0F);
        Lighting.setupForFlatItems();
        minecraft.getItemRenderer().render(bundle, ItemTransforms.TransformType.GUI, false, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                minecraft.getModelManager().getModel(Bundles.openModel(bundle.getItem(), back)));
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }
}
