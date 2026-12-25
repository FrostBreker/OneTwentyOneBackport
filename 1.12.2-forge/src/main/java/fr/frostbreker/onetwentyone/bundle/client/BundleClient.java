package fr.frostbreker.onetwentyone.bundle.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.BundleItem;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.GuiContainerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** An open bundle in the menus, with the chosen item that peeps out of it. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class BundleClient {
    private static final int DEPTH = 150;

    private BundleClient() {
    }

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        addOpenModels(Bundles.BUNDLE.get());
        Bundles.DYED.values().forEach(bundle -> addOpenModels(bundle.get()));
    }

    /** The model file of the bundle changes to the back of the open one while an item is chosen. */
    private static void addOpenModels(Item bundle) {
        ModelBakery.registerItemVariants(bundle, bundle.getRegistryName(), Bundles.openModel(bundle, true), Bundles.openModel(bundle, false));
        bundle.addPropertyOverride(OneTwentyOneMod.id("open"), (stack, level, entity) -> BundleActions.chosenItem(stack).isEmpty() ? 0.0F : 1.0F);
    }

    /** The item and the front of the bundle over its back. */
    @SubscribeEvent
    public static void onForeground(GuiContainerEvent.DrawForeground event) {
        Slot slot = event.getGuiContainer().getSlotUnderMouse();
        ItemStack chosen = slot == null || !(slot.getStack().getItem() instanceof BundleItem) ? ItemStack.EMPTY : BundleActions.chosenItem(slot.getStack());
        if (chosen.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        RenderItem items = minecraft.getRenderItem();
        float before = items.zLevel;
        items.zLevel = DEPTH;
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        items.renderItemAndEffectIntoGUI(chosen, slot.xPos, slot.yPos);
        items.zLevel = before;
        RenderHelper.disableStandardItemLighting();
        IBakedModel front = items.getItemModelMesher().getModelManager().getModel(new ModelResourceLocation(Bundles.openModel(slot.getStack().getItem(), false), "inventory"));
        minecraft.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.translate(slot.xPos + 8.0F, slot.yPos + 8.0F, 2 * DEPTH + 50.0F);
        GlStateManager.scale(16.0F, -16.0F, 16.0F);
        items.renderItem(slot.getStack(), ForgeHooksClient.handleCameraTransforms(front, ItemCameraTransforms.TransformType.GUI, false));
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        // The number of items of the slot stays before the bundle.
        GlStateManager.disableDepth();
    }
}
