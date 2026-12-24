package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.frostbreker.onetwentyone.pot.PotStorage;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shows the wobble of a pot that somebody used. */
@Mixin(DecoratedPotRenderer.class)
public abstract class DecoratedPotRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/DecoratedPotBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/Material;buffer(Lnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Function;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private void onetwentyone$wobble(DecoratedPotBlockEntity pot, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo info) {
        PotStorage storage = (PotStorage) pot;
        int style = storage.onetwentyone$getWobble();
        if (style < 0 || pot.getLevel() == null) {
            return;
        }
        float progress = (pot.getLevel().getGameTime() - storage.onetwentyone$getWobbleStart() + partialTick) / PotStorage.duration(style);
        if (progress < 0.0F || progress > 1.0F) {
            return;
        }
        if (style == PotStorage.TOOK) {
            float turn = progress * Mth.TWO_PI;
            pose.rotateAround(Axis.XP.rotation(-1.5F * (Mth.cos(turn) + 0.5F) * Mth.sin(turn / 2.0F) / 64.0F), 0.5F, 0.0F, 0.5F);
            pose.rotateAround(Axis.ZP.rotation(Mth.sin(turn) / 64.0F), 0.5F, 0.0F, 0.5F);
        } else {
            pose.rotateAround(Axis.YP.rotation(Mth.sin(-progress * 3.0F * Mth.PI) * 0.125F * (1.0F - progress)), 0.5F, 0.0F, 0.5F);
        }
    }
}
