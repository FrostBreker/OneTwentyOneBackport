package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.copper.LightningRodBlock;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/** Lightning powers the lightning rods of every age, and cleans the copper of the mod. */
@Mixin(LightningBoltEntity.class)
public abstract class LightningBoltMixin extends Entity {
    @Shadow
    private int life;

    protected LightningBoltMixin(EntityType<?> type, World level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onetwentyone$strike(CallbackInfo info) {
        if (this.life != 2 || this.level.isClientSide) {
            return;
        }
        BlockPos struck = new BlockPos(this.getX(), this.getY() - 1.0E-6D, this.getZ());
        BlockState state = this.level.getBlockState(struck);
        if (state.getBlock() instanceof LightningRodBlock) {
            ((LightningRodBlock) state.getBlock()).onLightningStrike(state, this.level, struck);
            struck = struck.relative(state.getValue(LightningRodBlock.FACING).getOpposite());
            state = this.level.getBlockState(struck);
        }
        BlockState first = state;
        for (Optional<Block> before = CopperWeatheringHelper.getPreviousOxidation(first.getBlock()); before.isPresent();
                before = CopperWeatheringHelper.getPreviousOxidation(first.getBlock())) {
            first = Later.withPropertiesOf(before.get(), first);
        }
        if (first != state) {
            this.level.setBlockAndUpdate(struck, first);
        }
        if (first != state || CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent()) {
            for (int walks = 3 + this.random.nextInt(3); walks > 0; walks--) {
                this.onetwentyone$cleanAround(struck, 1 + this.random.nextInt(8));
            }
        }
    }

    @Unique
    private void onetwentyone$cleanAround(BlockPos start, int steps) {
        BlockPos pos = start;
        for (int i = 0; i < steps && pos != null; i++) {
            BlockPos next = null;
            for (int tries = 0; tries < 10 && next == null; tries++) {
                BlockPos near = pos.offset(this.random.nextInt(3) - 1, this.random.nextInt(3) - 1, this.random.nextInt(3) - 1);
                BlockState state = this.level.getBlockState(near);
                Optional<Block> before = CopperWeatheringHelper.getPreviousOxidation(state.getBlock());
                if (before.isPresent()) {
                    this.level.setBlockAndUpdate(near, Later.withPropertiesOf(before.get(), state));
                }
                if (before.isPresent() || CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent()) {
                    this.level.levelEvent(3002, near, -1);
                    next = near;
                }
            }
            pos = next;
        }
    }
}
