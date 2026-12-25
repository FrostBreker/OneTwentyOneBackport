package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.BooleanSupplier;

/** The pale moss carpet: it climbs on the walls that it touches, up to a second block that has no base. */
public class MossyCarpetBlock extends LaterBlock implements IGrowable {
    /** How high the moss stands at one side. */
    public enum Wall implements IStringSerializable {
        NONE, LOW, TALL;

        @Override
        public String getName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static final PropertyEnum<Wall>[] SIDES = new PropertyEnum[]{side("south"), side("west"), side("north"), side("east")};
    public static final PropertyBool BASE = PropertyBool.create("bottom");
    private static final VoxelShape FLOOR = VoxelShape.box(0.0D, 0.0D, 0.0D, 16.0D, 1.0D, 16.0D);
    private final Map<IBlockState, VoxelShape> shapes = new HashMap<>();

    public MossyCarpetBlock(Props properties) {
        super(properties);
        IBlockState state = this.blockState.getBaseState().withProperty(BASE, true);
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            state = state.withProperty(side(direction), Wall.NONE);
        }
        this.setDefaultState(state);
        for (IBlockState each : this.blockState.getValidStates()) {
            this.shapes.put(each, shape(each));
        }
    }

    public static PropertyEnum<Wall> side(EnumFacing direction) {
        return SIDES[direction.getHorizontalIndex()];
    }

    private static PropertyEnum<Wall> side(String name) {
        return PropertyEnum.create(name, Wall.class);
    }

    // The sides of the lower half follow the walls around, so they are not saved. Those of the upper half are low or missing: four of them, never all missing.

    @Override
    public int getMetaFromState(IBlockState state) {
        int meta = 0;
        for (int side = 0; side < SIDES.length && !state.getValue(BASE); side++) {
            meta |= state.getValue(SIDES[side]) == Wall.NONE ? 0 : 1 << side;
        }
        return meta;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        IBlockState state = this.getDefaultState().withProperty(BASE, meta == 0);
        for (int side = 0; side < SIDES.length; side++) {
            state = state.withProperty(SIDES[side], (meta >> side & 1) == 0 ? Wall.NONE : Wall.LOW);
        }
        return state;
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.getValue(BASE) ? fit(state, level, pos, true) : state;
    }

    private static VoxelShape shape(IBlockState state) {
        VoxelShape shape = state.getValue(BASE) ? FLOOR : VoxelShape.EMPTY;
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            Wall wall = state.getValue(side(direction));
            if (wall != Wall.NONE) {
                double top = wall == Wall.LOW ? 10.0D : 16.0D;
                shape = VoxelShape.or(shape, VoxelShape.box(direction == EnumFacing.EAST ? 15.0D : 0.0D, 0.0D, direction == EnumFacing.SOUTH ? 15.0D : 0.0D,
                        direction == EnumFacing.WEST ? 1.0D : 16.0D, top, direction == EnumFacing.NORTH ? 1.0D : 16.0D));
            }
        }
        return shape.isEmpty() ? VoxelShape.BLOCK : shape;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BASE, SIDES[0], SIDES[1], SIDES[2], SIDES[3]);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.shapes.get(this.getActualState(state, level, pos));
    }

    @Override
    public VoxelShape getCollisionShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.getValue(BASE) ? FLOOR : VoxelShape.EMPTY;
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        IBlockState below = level.getBlockState(pos.down());
        return state.getValue(BASE) ? below.getMaterial() != Material.AIR : below.getBlock() == this && below.getValue(BASE);
    }

    private static boolean hasFaces(IBlockState state) {
        if (state.getValue(BASE)) {
            return true;
        }
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            if (state.getValue(side(direction)) != Wall.NONE) {
                return true;
            }
        }
        return false;
    }

    /** Fits the sides to the walls around. With {@code grow}, moss comes on every wall that can hold it. */
    private static IBlockState fit(IBlockState state, IBlockAccess level, BlockPos pos, boolean grow) {
        boolean all = grow || state.getValue(BASE);
        IBlockState above = level.getBlockState(pos.up());
        IBlockState below = level.getBlockState(pos.down());
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            PropertyEnum<Wall> side = side(direction);
            BlockPos wallPos = pos.offset(direction);
            Wall wall = !Later.canAttachTo(level, direction, wallPos, level.getBlockState(wallPos)) ? Wall.NONE
                    : all ? Wall.LOW : state.getValue(side);
            if (wall == Wall.LOW) {
                if (above.getBlock() == state.getBlock() && above.getValue(side) != Wall.NONE && !above.getValue(BASE)) {
                    wall = Wall.TALL;
                }
                if (!state.getValue(BASE) && below.getBlock() == state.getBlock()
                        && !Later.canAttachTo(level, direction, wallPos.down(), level.getBlockState(wallPos.down()))) {
                    wall = Wall.NONE;
                }
            }
            state = state.withProperty(side, wall);
        }
        return state;
    }

    /** The upper half that may grow above a carpet, or air. */
    private static IBlockState upperHalf(IBlockAccess level, BlockPos pos, BooleanSupplier keepSide) {
        Block carpet = PaleGarden.PALE_MOSS_CARPET.get();
        IBlockState there = level.getBlockState(pos.up());
        boolean isCarpet = there.getBlock() == carpet;
        if (isCarpet ? there.getValue(BASE) : !there.getMaterial().isReplaceable()) {
            return Blocks.AIR.getDefaultState();
        }
        IBlockState upper = fit(carpet.getDefaultState().withProperty(BASE, false), level, pos.up(), true);
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            if (upper.getValue(side(direction)) != Wall.NONE && !keepSide.getAsBoolean()) {
                upper = upper.withProperty(side(direction), Wall.NONE);
            }
        }
        return hasFaces(upper) && upper != there ? upper : Blocks.AIR.getDefaultState();
    }

    /** Used by the world generation. */
    public static void placeAt(World level, BlockPos pos, Random random, int flags) {
        IBlockState state = fit(PaleGarden.PALE_MOSS_CARPET.get().getDefaultState(), level, pos, true);
        level.setBlockState(pos, state, flags);
        IBlockState upper = upperHalf(level, pos, random::nextBoolean);
        if (upper.getMaterial() != Material.AIR) {
            level.setBlockState(pos.up(), upper, flags);
        }
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        return fit(this.getDefaultState(), context.getLevel(), context.getClickedPos(), true);
    }

    @Override
    public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, @Nullable EntityLivingBase placer, ItemStack stack) {
        if (!level.isRemote) {
            IBlockState upper = upperHalf(level, pos, level.rand::nextBoolean);
            if (upper.getMaterial() != Material.AIR) {
                level.setBlockState(pos.up(), upper, 3);
            }
        }
    }

    @Override
    public IBlockState updateShape(IBlockState state, EnumFacing direction, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        if (!this.canSurvive(state, level, pos)) {
            return Blocks.AIR.getDefaultState();
        }
        IBlockState next = state.getValue(BASE) ? state : fit(state, level, pos, false);
        return hasFaces(next) ? next : Blocks.AIR.getDefaultState();
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        IBlockState next = state;
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            next = next.withProperty(side(rotation.rotate(direction)), state.getValue(side(direction)));
        }
        return next;
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        IBlockState next = state;
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            next = next.withProperty(side(mirror.mirror(direction)), state.getValue(side(direction)));
        }
        return next;
    }

    /** Only the lower half is a carpet that one can take. */
    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) {
        return state.getValue(BASE) ? 1 : 0;
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean clientSide) {
        return state.getValue(BASE) && upperHalf(level, pos, () -> true).getMaterial() != Material.AIR;
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        IBlockState upper = upperHalf(level, pos, () -> true);
        if (upper.getMaterial() != Material.AIR) {
            level.setBlockState(pos.up(), upper, 3);
        }
    }
}
