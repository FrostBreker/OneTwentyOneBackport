package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A cactus tries once to flower halfway to its next block. A cactus of full height gets this chance too. */
@Mixin(CactusBlock.class)
public abstract class CactusBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$flower(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo info) {
        BlockPos above = pos.above();
        if (!level.isEmptyBlock(above) || !BackportCapabilities.isFeatureEnabled(SpringToLife.FEATURE)) {
            return;
        }
        Block cactus = state.getBlock();
        int height = 1;
        while (height < 3 && level.getBlockState(pos.below(height)).is(cactus)) {
            height++;
        }
        int age = state.getValue(CactusBlock.AGE);
        boolean flowers = age == 8 && cactus.defaultBlockState().canSurvive(level, above) && random.nextDouble() <= (height >= 3 ? 0.25D : 0.1D);
        if (flowers) {
            level.setBlockAndUpdate(above, SpringToLife.CACTUS_FLOWER.get().defaultBlockState());
        }
        if (flowers || height >= 3) {
            if (age < 15) {
                level.setBlock(pos, state.setValue(CactusBlock.AGE, age + 1), 4);
            }
            info.cancel();
        }
    }
}
