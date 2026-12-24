package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperChestBlock;
import fr.frostbreker.onetwentyone.copper.client.CopperClient;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The texture of a copper chest, which it keeps at Christmas. */
@Mixin(ChestRenderer.class)
public abstract class ChestRendererMixin {
    @Inject(method = "getMaterial", at = @At("HEAD"), cancellable = true, remap = false)
    private void onetwentyone$copperTexture(BlockEntity entity, ChestType type, CallbackInfoReturnable<Material> info) {
        if (entity.getBlockState().getBlock() instanceof CopperChestBlock chest) {
            info.setReturnValue(CopperClient.chestTexture(chest.getOxidation(), type));
        }
    }
}
