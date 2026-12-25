package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** The heavy core of the ominous vaults, from which the mace is made. */
public class HeavyCoreBlock extends LaterBlock {
    private static final VoxelShape SHAPE = VoxelShape.box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0);

    public HeavyCoreBlock(Props properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPE;
    }
}
