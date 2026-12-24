package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.rule.WorldRules;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.TNTBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Where TNT is switched off, it stays a block. */
@Mixin(TNTBlock.class)
public abstract class TntBlockMixin {
    @Unique
    private static void onetwentyone$check(World level, CallbackInfo info) {
        if (!WorldRules.allows(level, WorldRules.TNT_EXPLODES)) {
            info.cancel();
        }
    }

    @Inject(method = "onPlace", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onPlace(BlockState state, World level, BlockPos pos, BlockState before, boolean moved, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "neighborChanged", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onSignal(BlockState state, World level, BlockPos pos, Block block, BlockPos from, boolean moved, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "wasExploded", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onExplosion(World level, BlockPos pos, Explosion explosion, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "onProjectileHit", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onArrow(World level, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "explode(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/LivingEntity;)V", at = @At("HEAD"), cancellable = true)
    private static void onetwentyone$onLight(World level, BlockPos pos, LivingEntity igniter, CallbackInfo info) {
        onetwentyone$check(level, info);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$onUse(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit, CallbackInfoReturnable<ActionResultType> callback) {
        ItemStack stack = player.getItemInHand(hand);
        if ((Later.is(stack, Items.FLINT_AND_STEEL) || Later.is(stack, Items.FIRE_CHARGE)) && !WorldRules.allows(level, WorldRules.TNT_EXPLODES)) {
            player.displayClientMessage(new TranslationTextComponent("block.onetwentyone.tnt.disabled"), true);
            callback.setReturnValue(ActionResultType.PASS);
        }
    }
}
