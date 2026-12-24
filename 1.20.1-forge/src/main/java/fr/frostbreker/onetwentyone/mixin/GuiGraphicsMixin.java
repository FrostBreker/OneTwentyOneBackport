package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.client.BundleClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A bundle of which an item is chosen is drawn open, with that item in it. */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Inject(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$drawOpenBundle(LivingEntity holder, Level level, ItemStack stack, int x, int y, int seed, int depth, CallbackInfo callback) {
        if (stack.getItem() instanceof BundleItem) {
            ItemStack chosen = BundleActions.chosenItem(stack);
            if (!chosen.isEmpty()) {
                BundleClient.drawOpen((GuiGraphics) (Object) this, stack, chosen, x, y);
                callback.cancel();
            }
        }
    }
}
