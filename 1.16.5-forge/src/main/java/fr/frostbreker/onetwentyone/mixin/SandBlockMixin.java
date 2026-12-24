package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.DesertSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

/** The wind in the desert. */
@Mixin(SandBlock.class)
public abstract class SandBlockMixin extends FallingBlock {
    private SandBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        super.animateTick(state, level, pos, random);
        DesertSounds.sand(level, pos, random);
    }
}
