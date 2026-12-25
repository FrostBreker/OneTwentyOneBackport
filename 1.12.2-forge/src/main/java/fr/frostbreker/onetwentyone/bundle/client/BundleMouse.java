package fr.frostbreker.onetwentyone.bundle.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.BundleChoicePacket;
import fr.frostbreker.onetwentyone.bundle.BundleClickPacket;
import fr.frostbreker.onetwentyone.bundle.BundleItem;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import javax.annotation.Nullable;

/** The clicks with bundles in the menus, and the wheel, which chooses the item that comes out next. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class BundleMouse {
    private static final int LEFT_BUTTON = 0;
    private static final int RIGHT_BUTTON = 1;
    private static @Nullable Slot hovered;
    /** The button whose release the game must not see. */
    private static int pressed = -1;

    private BundleMouse() {
    }

    private static @Nullable Slot bundleUnderMouse(GuiScreen screen) {
        Slot slot = screen instanceof GuiContainer container ? container.getSlotUnderMouse() : null;
        return slot != null && slot.getStack().getItem() instanceof BundleItem && Bundles.isEnabled() ? slot : null;
    }

    /** In the creative menu the slots of the inventory are wrapped, and other slots hold samples. */
    private static boolean isOwn(GuiContainer screen, Slot slot, EntityPlayer player) {
        return !(screen instanceof GuiContainerCreative) || slot.inventory == player.inventory;
    }

    @SubscribeEvent
    public static void onMouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && scroll(event.getGui(), wheel > 0 ? 1 : -1)) {
            event.setCanceled(true);
            return;
        }
        int button = Mouse.getEventButton();
        if (button < 0 || !(event.getGui() instanceof GuiContainer screen)) {
            return;
        }
        if (!Mouse.getEventButtonState()) {
            if (button == pressed) {
                pressed = -1;
                event.setCanceled(true);
            }
            return;
        }
        pressed = -1;
        Slot slot = screen.getSlotUnderMouse();
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (GuiScreen.isShiftKeyDown()) {
            // The bundle is about to move to another slot.
            forget(bundleUnderMouse(screen));
            return;
        }
        if (slot == null || button != LEFT_BUTTON && button != RIGHT_BUTTON || !isOwn(screen, slot, player)
                || !BundleActions.concerns(slot, player.inventory.getItemStack(), button == RIGHT_BUTTON)) {
            return;
        }
        BundleActions.click(slot, button == RIGHT_BUTTON, player);
        if (screen instanceof GuiContainerCreative) {
            // The client has the word in this menu.
            player.inventoryContainer.detectAndSendChanges();
        } else {
            ModNetwork.sendToServer(new BundleClickPacket(screen.inventorySlots.windowId, slot.slotNumber, button == RIGHT_BUTTON));
        }
        pressed = button;
        event.setCanceled(true);
    }

    private static boolean scroll(GuiScreen screen, int steps) {
        Slot slot = bundleUnderMouse(screen);
        int shown = slot == null ? 0 : BundleActions.shown(BundleActions.contents(slot.getStack()).size());
        if (shown == 0) {
            return false;
        }
        int chosen = BundleActions.chosen(slot.getStack());
        choose(slot, Math.floorMod(Math.max(-1, chosen - steps), shown));
        return true;
    }

    private static void choose(Slot slot, int index) {
        ItemStack bundle = slot.getStack();
        if (BundleActions.chosen(bundle) != index) {
            BundleActions.choose(bundle, index);
            ModNetwork.sendToServer(new BundleChoicePacket(slot.slotNumber, index));
        }
    }

    private static void forget(@Nullable Slot slot) {
        if (slot != null && slot.getStack().getItem() instanceof BundleItem) {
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
        pressed = -1;
    }

    @SubscribeEvent
    public static void onKey(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        for (KeyBinding key : Minecraft.getMinecraft().gameSettings.keyBindsHotbar) {
            if (Keyboard.getEventKeyState() && key.isActiveAndMatches(Keyboard.getEventKey())) {
                forget(bundleUnderMouse(event.getGui()));
            }
        }
    }
}
