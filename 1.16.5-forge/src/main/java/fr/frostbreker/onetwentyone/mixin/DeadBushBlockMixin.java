package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.DesertSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.DeadBushBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

@Mixin(DeadBushBlock.class)
public abstract class DeadBushBlockMixin extends BushBlock {
    private DeadBushBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        super.animateTick(state, level, pos, random);
        DesertSounds.deadBush(level, pos, random);
    }
}
