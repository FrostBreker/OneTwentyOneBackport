package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockWall;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** A wall without the cobblestone variants of the wall of the game. */
public class ModWall extends Block {
    public static final PropertyBool UP = PropertyBool.create("up");
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");

    public ModWall(Block base) {
        this(Props.copy(base));
    }

    public ModWall(Props props) {
        super(props.material, props.color);
        props.apply(this);
        this.setSoundType(props.sound);
        this.setDefaultState(this.blockState.getBaseState().withProperty(UP, true).withProperty(NORTH, false).withProperty(EAST, false)
                .withProperty(SOUTH, false).withProperty(WEST, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, UP, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return 0;
    }

    private boolean connects(IBlockAccess level, BlockPos pos, EnumFacing side) {
        BlockPos other = pos.offset(side);
        IBlockState state = level.getBlockState(other);
        Block block = state.getBlock();
        BlockFaceShape shape = state.getBlockFaceShape(level, other, side.getOpposite());
        return shape == BlockFaceShape.MIDDLE_POLE_THICK || block instanceof BlockWall || block instanceof ModWall
                || shape == BlockFaceShape.MIDDLE_POLE && block instanceof BlockFenceGate
                || shape == BlockFaceShape.SOLID && !isExceptBlockForAttachWithPiston(block);
    }

    @Override
    public boolean canBeConnectedTo(IBlockAccess level, BlockPos pos, EnumFacing facing) {
        Block other = level.getBlockState(pos.offset(facing)).getBlock();
        return other instanceof BlockWall || other instanceof ModWall || other instanceof BlockFenceGate;
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess level, BlockPos pos) {
        boolean north = this.connects(level, pos, EnumFacing.NORTH);
        boolean east = this.connects(level, pos, EnumFacing.EAST);
        boolean south = this.connects(level, pos, EnumFacing.SOUTH);
        boolean west = this.connects(level, pos, EnumFacing.WEST);
        boolean straight = north && south && !east && !west || !north && !south && east && west;
        return state.withProperty(UP, !straight || !level.isAirBlock(pos.up())).withProperty(NORTH, north).withProperty(EAST, east)
                .withProperty(SOUTH, south).withProperty(WEST, west);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        IBlockState s = this.getActualState(state, level, pos);
        double side = s.getValue(UP) ? 0.25 : 0.3125;
        double top = s.getValue(UP) ? 1.0 : 0.875;
        return new AxisAlignedBB(s.getValue(WEST) ? 0 : side, 0, s.getValue(NORTH) ? 0 : side,
                s.getValue(EAST) ? 1 : 1 - side, top, s.getValue(SOUTH) ? 1 : 1 - side);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        AxisAlignedBB box = this.getBoundingBox(state, level, pos);
        return new AxisAlignedBB(box.minX, box.minY, box.minZ, box.maxX, 1.5, box.maxZ);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isPassable(IBlockAccess level, BlockPos pos) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing face) {
        return face != EnumFacing.UP && face != EnumFacing.DOWN ? BlockFaceShape.MIDDLE_POLE_THICK : BlockFaceShape.CENTER_BIG;
    }

    @Override
    public boolean canPlaceTorchOnTop(IBlockState state, IBlockAccess level, BlockPos pos) {
        return true;
    }
}
