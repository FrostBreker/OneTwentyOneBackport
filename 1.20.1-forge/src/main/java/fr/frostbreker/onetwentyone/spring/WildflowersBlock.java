package fr.frostbreker.onetwentyone.spring;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One to four wildflowers in a block. */
public class WildflowersBlock extends PinkPetalsBlock {
    private static final SegmentShapes SHAPES = new SegmentShapes(3.0D);

    public WildflowersBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING), state.getValue(AMOUNT));
    }
}
