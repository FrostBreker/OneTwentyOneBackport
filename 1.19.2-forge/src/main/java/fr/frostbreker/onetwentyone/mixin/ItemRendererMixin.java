package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.client.BundleClient;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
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

    @Inject(method = "tryRenderGuiItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;IIII)V", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$drawOpenBundle(LivingEntity holder, ItemStack stack, int x, int y, int seed, int depth, CallbackInfo callback) {
        if (stack.getItem() instanceof BundleItem) {
            ItemStack chosen = BundleActions.chosenItem(stack);
            if (!chosen.isEmpty()) {
                BundleClient.drawOpen(new GuiGraphics(new PoseStack(), (int) this.blitOffset), stack, chosen, x, y);
                callback.cancel();
            }
        }
    }
}
