package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ChorusFlowerBlock.class, PointedDripstoneBlock.class})
public abstract class ProjectileTargetMixin {
    @Redirect(method = "onProjectileHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/Projectile;mayInteract(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean onetwentyone$projectileRule(Projectile projectile, Level level, BlockPos pos) {
        return projectile.mayInteract(level, pos) && WorldRules.allows(level, WorldRules.PROJECTILES_BREAK_BLOCKS);
    }
}
