package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.bundle.Bundles;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The contents of a bundle also show while an item is held over it. */
@Mixin(AbstractContainerScreen.class)
public abstract class BundleScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    @Redirect(method = "renderTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 0))
    private boolean onetwentyone$showWithItemInHand(ItemStack carried) {
        return carried.isEmpty() || this.hoveredSlot != null && this.hoveredSlot.getItem().getItem() instanceof BundleItem && Bundles.isEnabled();
    }
}
