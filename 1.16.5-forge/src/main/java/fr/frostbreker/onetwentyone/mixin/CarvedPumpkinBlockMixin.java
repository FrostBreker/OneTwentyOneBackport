package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperAge;
import net.minecraft.block.CarvedPumpkinBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The copper golem, after the snow golem and the iron golem have been tried. */
@Mixin(CarvedPumpkinBlock.class)
public abstract class CarvedPumpkinBlockMixin {
    @Inject(method = "trySpawnGolem", at = @At("TAIL"))
    private void onetwentyone$buildCopperGolem(World level, BlockPos pos, CallbackInfo info) {
        CopperAge.buildGolem(level, pos);
    }

    @Inject(method = "canSpawnGolem", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$canBuildCopperGolem(IWorldReader level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (!info.getReturnValue() && CopperAge.canBuildGolem(level, pos)) {
            info.setReturnValue(true);
        }
    }
}
