package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChorusFlowerBlock;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Projectiles may be kept from breaking blocks. */
@Mixin(ChorusFlowerBlock.class)
public abstract class ProjectileTargetMixin {
    @Inject(method = "onProjectileHit", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$projectileRule(World level, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile, CallbackInfo info) {
        if (!WorldRules.allows(level, WorldRules.PROJECTILES_BREAK_BLOCKS)) {
            info.cancel();
        }
    }
}
