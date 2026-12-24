package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Where TNT is switched off, it stays a block. */
@Mixin(TntBlock.class)
public abstract class TntBlockMixin {
    @Unique
    private static void onetwentyone$check(Level level, CallbackInfo info) {
        if (!WorldRules.allows(level, WorldRules.TNT_EXPLODES)) {
            info.cancel();
        }
    }

    @Inject(method = "onPlace", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onPlace(BlockState state, Level level, BlockPos pos, BlockState before, boolean moved, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "neighborChanged", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onSignal(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "wasExploded", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onExplosion(Level level, BlockPos pos, Explosion explosion, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "onProjectileHit", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onArrow(Level level, BlockState state, BlockHitResult hit, Projectile projectile, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "explode(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("HEAD"), cancellable = true)
    private static void onetwentyone$onLight(Level level, BlockPos pos, LivingEntity igniter, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        ItemStack stack = player.getItemInHand(hand);
        if ((stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) && !WorldRules.allows(level, WorldRules.TNT_EXPLODES)) {
            player.displayClientMessage(new TranslatableComponent("block.onetwentyone.tnt.disabled"), true);
            callback.setReturnValue(InteractionResult.PASS);
        }
    }
}
