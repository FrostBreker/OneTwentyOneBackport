package fr.frostbreker.onetwentyone.bundle.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.BundleChoicePacket;
import fr.frostbreker.onetwentyone.bundle.BundleItem;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The wheel over a bundle chooses the item that comes out next. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
public final class BundleMouse {
    private static double turned;
    private static Slot hovered;

    private BundleMouse() {
    }

    private static Slot bundleUnderMouse(Screen screen) {
        Slot slot = screen instanceof ContainerScreen<?> container ? container.getSlotUnderMouse() : null;
        return slot != null && slot.getItem().getItem() instanceof BundleItem && Bundles.isEnabled() ? slot : null;
    }

    @SubscribeEvent
    public static void onScroll(GuiScreenEvent.MouseScrollEvent.Pre event) {
        Slot slot = bundleUnderMouse(event.getGui());
        int shown = slot == null ? 0 : BundleActions.shown(BundleActions.contents(slot.getItem()).size());
        if (shown == 0) {
            return;
        }
        if (Math.signum(event.getScrollDelta()) != Math.signum(turned)) {
            turned = 0.0D;
        }
        turned += event.getScrollDelta();
        int steps = (int) turned;
        if (steps != 0) {
            turned -= steps;
            int chosen = BundleActions.chosen(slot.getItem());
            choose(slot, MathHelper.positiveModulo(Math.max(-1, chosen - MathHelper.sign(steps)), shown));
        }
        event.setCanceled(true);
    }

    private static void choose(Slot slot, int index) {
        ItemStack bundle = slot.getItem();
        if (BundleActions.chosen(bundle) != index) {
            BundleActions.choose(bundle, index);
            ModNetwork.CHANNEL.sendToServer(new BundleChoicePacket(slot.index, index));
        }
    }

    private static void forget(Slot slot) {
        if (slot != null && slot.getItem().getItem() instanceof BundleItem) {
            choose(slot, BundleActions.NONE);
        }
    }

    @SubscribeEvent
    public static void onRender(GuiScreenEvent.DrawScreenEvent.Post event) {
        Slot slot = bundleUnderMouse(event.getGui());
        if (hovered != slot) {
            forget(hovered);
            hovered = slot;
        }
    }

    @SubscribeEvent
    public static void onClose(GuiOpenEvent event) {
        forget(hovered);
        hovered = null;
    }

    /** The bundle is about to move to another slot. */
    @SubscribeEvent
    public static void onClick(GuiScreenEvent.MouseClickedEvent.Pre event) {
        if (Screen.hasShiftDown()) {
            forget(bundleUnderMouse(event.getGui()));
        }
    }

    @SubscribeEvent
    public static void onKey(GuiScreenEvent.KeyboardKeyPressedEvent.Pre event) {
        net.minecraft.client.GameSettings options = event.getGui().getMinecraft().options;
        boolean swap = options.keySwapOffhand.matches(event.getKeyCode(), event.getScanCode());
        for (net.minecraft.client.settings.KeyBinding key : options.keyHotbarSlots) {
            swap |= key.matches(event.getKeyCode(), event.getScanCode());
        }
        if (swap) {
            forget(bundleUnderMouse(event.getGui()));
        }
    }
}
