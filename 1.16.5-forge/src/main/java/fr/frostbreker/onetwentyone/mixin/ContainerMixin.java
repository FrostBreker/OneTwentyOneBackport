package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.BundleItem;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Clicks with a bundle, or on one. */
@Mixin(value = Container.class, priority = 900)
public abstract class ContainerMixin {
    @Shadow
    @Final
    public List<Slot> slots;
    @Shadow
    private int quickcraftStatus;

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$clickBundle(int index, int button, ClickType type, PlayerEntity player, CallbackInfoReturnable<ItemStack> callback) {
        if (type != ClickType.PICKUP || button != 0 && button != 1 || index < 0 || index >= this.slots.size() || this.quickcraftStatus != 0 || !Bundles.isEnabled()) {
            return;
        }
        Slot slot = this.slots.get(index);
        ItemStack carried = player.inventory.getCarried();
        ItemStack stack = slot.getItem();
        if (carried.getItem() instanceof BundleItem && BundleActions.clickSlot(carried, slot, button == 1, player)
                || stack.getItem() instanceof BundleItem && BundleActions.clickBundle(stack, carried, slot, button == 1, player)) {
            slot.setChanged();
            callback.setReturnValue(ItemStack.EMPTY);
        }
    }
}
