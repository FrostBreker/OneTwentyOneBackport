package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.BundleItem;
import fr.frostbreker.onetwentyone.bundle.client.BundleClient;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A bundle of which an item is chosen is drawn open, with that item in it. */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Shadow
    public float blitOffset;

    @Inject(method = "tryRenderGuiItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;II)V", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$drawOpenBundle(LivingEntity holder, ItemStack stack, int x, int y, CallbackInfo callback) {
        if (stack.getItem() instanceof BundleItem) {
            ItemStack chosen = BundleActions.chosenItem(stack);
            if (!chosen.isEmpty()) {
                BundleClient.drawOpen(new GuiGraphics(new MatrixStack(), (int) this.blitOffset), stack, chosen, x, y);
                callback.cancel();
            }
        }
    }
}
