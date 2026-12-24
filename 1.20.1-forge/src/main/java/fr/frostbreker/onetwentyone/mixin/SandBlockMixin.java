package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.DesertSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** The wind in the desert. */
@Mixin(SandBlock.class)
public abstract class SandBlockMixin extends FallingBlock {
    private SandBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        DesertSounds.sand(level, pos, random);
    }
}
