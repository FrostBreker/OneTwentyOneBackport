package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.DesertSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DeadBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

@Mixin(DeadBushBlock.class)
public abstract class DeadBushBlockMixin extends BushBlock {
    private DeadBushBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, Random random) {
        super.animateTick(state, level, pos, random);
        DesertSounds.deadBush(level, pos, random);
    }
}
