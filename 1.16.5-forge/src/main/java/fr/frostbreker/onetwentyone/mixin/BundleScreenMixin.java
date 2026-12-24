package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.bundle.BundleItem;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The contents of a bundle also show while an item is held over it. */
@Mixin(ContainerScreen.class)
public abstract class BundleScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    @Redirect(method = "renderTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isEmpty()Z", ordinal = 0))
    private boolean onetwentyone$showWithItemInHand(ItemStack carried) {
        return carried.isEmpty() || this.hoveredSlot != null && this.hoveredSlot.getItem().getItem() instanceof BundleItem && Bundles.isEnabled();
    }
}
