package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperChestBlock;
import fr.frostbreker.onetwentyone.copper.client.CopperClient;
import fr.frostbreker.onetwentyone.copper.client.CopperItemRenderer;
import net.minecraft.client.renderer.model.RenderMaterial;
import net.minecraft.client.renderer.tileentity.ChestTileEntityRenderer;
import net.minecraft.state.properties.ChestType;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The texture of a copper chest, which it keeps at Christmas. */
@Mixin(ChestTileEntityRenderer.class)
public abstract class ChestRendererMixin {
    @Inject(method = "getMaterial", at = @At("HEAD"), cancellable = true, remap = false)
    private void onetwentyone$copperTexture(TileEntity entity, ChestType type, CallbackInfoReturnable<RenderMaterial> info) {
        // The other chests of items are in no world and know no block.
        if ((entity.hasLevel() || entity instanceof CopperItemRenderer.ItemChest) && entity.getBlockState().getBlock() instanceof CopperChestBlock chest) {
            info.setReturnValue(CopperClient.chestTexture(chest.getOxidation(), type));
        }
    }
}
