package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** A slab with the "type" property of the later versions: one block for the bottom, top and double slab. */
public class ModSlab extends Block {
    public static final PropertyEnum<Type> TYPE = PropertyEnum.create("type", Type.class);
    private static final AxisAlignedBB BOTTOM = new AxisAlignedBB(0, 0, 0, 1, 0.5, 1);
    private static final AxisAlignedBB TOP = new AxisAlignedBB(0, 0.5, 0, 1, 1, 1);

    public ModSlab(Block base) {
        this(Props.copy(base));
    }

    public ModSlab(Props props) {
        super(props.material, props.color);
        props.apply(this);
        this.setSoundType(props.sound);
        this.setDefaultState(this.blockState.getBaseState().withProperty(TYPE, Type.BOTTOM));
        this.useNeighborBrightness = true;
        this.fullBlock = false;
        this.setLightOpacity(255);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TYPE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(TYPE, Type.values()[meta % 3]);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(TYPE).ordinal();
    }

    private static boolean isDouble(IBlockState state) {
        return state.getPropertyKeys().contains(TYPE) && state.getValue(TYPE) == Type.DOUBLE;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return switch (state.getValue(TYPE)) {
            case DOUBLE -> FULL_BLOCK_AABB;
            case TOP -> TOP;
            case BOTTOM -> BOTTOM;
        };
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return isDouble(state);
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return isDouble(state);
    }

    @Override
    public int getLightOpacity(IBlockState state, IBlockAccess level, BlockPos pos) {
        return isDouble(state) ? 255 : 0;
    }

    @Override
    public boolean isTopSolid(IBlockState state) {
        return state.getValue(TYPE) != Type.BOTTOM;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing face) {
        Type type = state.getValue(TYPE);
        return type == Type.DOUBLE || face == EnumFacing.UP && type == Type.TOP || face == EnumFacing.DOWN && type == Type.BOTTOM
                ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean doesSideBlockRendering(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing face) {
        return this.getBlockFaceShape(level, state, pos, face) == BlockFaceShape.SOLID;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing side) {
        return !(state.getValue(TYPE) == Type.BOTTOM && side == EnumFacing.UP || state.getValue(TYPE) == Type.TOP && side == EnumFacing.DOWN)
                ? super.shouldSideBeRendered(state, level, pos, side) : true;
    }

    @Override
    public IBlockState getStateForPlacement(World level, BlockPos pos, EnumFacing face, float x, float y, float z, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(TYPE, face == EnumFacing.DOWN || face != EnumFacing.UP && y > 0.5F ? Type.TOP : Type.BOTTOM);
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) {
        return isDouble(state) ? 2 : 1;
    }

    public enum Type implements IStringSerializable {
        BOTTOM, TOP, DOUBLE;

        @Override
        public String getName() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
