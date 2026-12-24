package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.LightningRodBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lightning goes to a rod nearby, and then no skeleton trap appears. */
@Mixin(ServerWorld.class)
public abstract class ServerLevelMixin {
    @Unique
    private boolean onetwentyone$struckRod;

    @Inject(method = "findLightingTargetAround", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$findRod(BlockPos pos, CallbackInfoReturnable<BlockPos> info) {
        ServerWorld self = (ServerWorld) (Object) this;
        BlockPos rod = LightningRodBlock.findRod(self, self.getHeightmapPos(Heightmap.Type.MOTION_BLOCKING, pos));
        this.onetwentyone$struckRod = rod != null;
        if (rod != null) {
            info.setReturnValue(rod.above());
        }
    }

    @Redirect(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/DifficultyInstance;getEffectiveDifficulty()F"))
    private float onetwentyone$noTrapOnRod(DifficultyInstance difficulty) {
        return this.onetwentyone$struckRod ? 0.0F : difficulty.getEffectiveDifficulty();
    }
}
