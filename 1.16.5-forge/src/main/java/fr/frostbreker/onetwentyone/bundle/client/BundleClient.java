package fr.frostbreker.onetwentyone.bundle.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BundleClient {
    private BundleClient() {
    }

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        addOpenModels(Bundles.BUNDLE.get());
        for (RegistryObject<Item> bundle : Bundles.DYED.values()) {
            addOpenModels(bundle.get());
        }
    }

    private static void addOpenModels(Item bundle) {
        ModelLoader.addSpecialModel(Bundles.openModel(bundle, true));
        ModelLoader.addSpecialModel(Bundles.openModel(bundle, false));
    }

    /** The back of the open bundle, the item that peeps out of it, its front. */
    public static void drawOpen(GuiGraphics graphics, ItemStack bundle, ItemStack chosen, int x, int y) {
        drawPart(graphics, bundle, x, y, true);
        graphics.renderItem(chosen, x, y);
        drawPart(graphics, bundle, x, y, false);
    }

    private static void drawPart(GuiGraphics graphics, ItemStack bundle, int x, int y, boolean back) {
        Minecraft minecraft = Minecraft.getInstance();
        MatrixStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + 8.0F, y + 8.0F, 150.0F + graphics.depth());
        pose.scale(16.0F, -16.0F, 16.0F);
        RenderHelper.setupForFlatItems();
        minecraft.getItemRenderer().render(bundle, ItemCameraTransforms.TransformType.GUI, false, pose, graphics.bufferSource(), Later.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                minecraft.getItemRenderer().getItemModelShaper().getModelManager().getModel(Bundles.openModel(bundle.getItem(), back)));
        graphics.flush();
        RenderHelper.setupFor3DItems();
        pose.popPose();
    }
}
