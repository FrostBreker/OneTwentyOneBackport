package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.passive.SquidEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(SquidEntity.class)
public abstract class SquidMixin {
    /** The ink of the young ones does not get as far. */
    @ModifyConstant(method = "spawnInk", constant = @Constant(doubleValue = 0.3D, ordinal = 2))
    private double onetwentyone$inkSpeed(double speed) {
        return ((SquidEntity) (Object) this).isBaby() ? 0.1D : speed;
    }
}
