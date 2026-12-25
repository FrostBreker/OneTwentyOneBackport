package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A copper block that lets the light through. */
public class CopperGrateBlock extends LaterBlock {
    public CopperGrateBlock(Props properties) {
        super(properties);
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.SOLID;
    }

    @Override
    public boolean canCreatureSpawn(IBlockState state, IBlockAccess level, BlockPos pos, EntityLiving.SpawnPlacementType type) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing side) {
        return !(level.getBlockState(pos.offset(side)).getBlock() instanceof CopperGrateBlock) && super.shouldSideBeRendered(state, level, pos, side);
    }
}
