package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;

/** A plant that needs a ground of its own. */
public class LaterPlantBlock extends LaterBlock implements IPlantable {
    public LaterPlantBlock(Props props) {
        super(props);
    }

    protected boolean mayPlaceOn(IBlockState ground, IBlockAccess level, BlockPos pos) {
        Block block = ground.getBlock();
        return block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.FARMLAND || block == Blocks.MYCELIUM;
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        IBlockState ground = level.getBlockState(pos.down());
        return this.mayPlaceOn(ground, level, pos.down()) || ground.getBlock().canSustainPlant(ground, level, pos.down(), EnumFacing.UP, this);
    }

    @Override
    public IBlockState updateShape(IBlockState state, EnumFacing side, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        return this.canSurvive(state, level, pos) ? state : Blocks.AIR.getDefaultState();
    }

    @Override
    public EnumPlantType getPlantType(IBlockAccess level, BlockPos pos) {
        return EnumPlantType.Plains;
    }

    @Override
    public IBlockState getPlant(IBlockAccess level, BlockPos pos) {
        IBlockState state = level.getBlockState(pos);
        return C.is(state, this) ? state : this.getDefaultState();
    }
}
