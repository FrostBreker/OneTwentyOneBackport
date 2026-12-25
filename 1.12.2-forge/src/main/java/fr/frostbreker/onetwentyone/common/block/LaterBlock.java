package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

/**
 * A block with the methods of the later versions: shapes of several boxes, changes that follow each neighbour, placement from a context.
 * It also turns its properties into metadata by itself.
 */
public class LaterBlock extends ModBlock implements C.Survives {
    private List<IProperty<?>> saved;

    public LaterBlock(Props props) {
        super(props);
        this.useNeighborBrightness = !props.opaque;
    }

    // --- metadata -----------------------------------------------------------------------------------------------

    /** Whether the property is part of the metadata. The others come from {@link #getActualState}. */
    protected boolean isSaved(IProperty<?> property) {
        return true;
    }

    private List<IProperty<?>> saved() {
        if (this.saved == null) {
            this.saved = new ArrayList<>();
            int states = 1;
            for (IProperty<?> property : this.blockState.getProperties()) {
                if (this.isSaved(property)) {
                    this.saved.add(property);
                    states *= property.getAllowedValues().size();
                }
            }
            if (states > 16) {
                throw new IllegalStateException(this.getClass().getName() + " has " + states + " states to save");
            }
        }
        return this.saved;
    }

    private static <T extends Comparable<T>> int indexOf(IBlockState state, IProperty<T> property) {
        return new ArrayList<>(property.getAllowedValues()).indexOf(state.getValue(property));
    }

    private static <T extends Comparable<T>> IBlockState withIndex(IBlockState state, IProperty<T> property, int index) {
        return state.withProperty(property, new ArrayList<>(property.getAllowedValues()).get(index));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        int meta = 0;
        for (IProperty<?> property : this.saved()) {
            meta = meta * property.getAllowedValues().size() + indexOf(state, property);
        }
        return meta;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        IBlockState state = this.getDefaultState();
        List<IProperty<?>> properties = this.saved();
        int rest = meta;
        for (int i = properties.size() - 1; i >= 0; i--) {
            Collection<?> values = properties.get(i).getAllowedValues();
            state = withIndex(state, properties.get(i), rest % values.size());
            rest /= values.size();
        }
        return state;
    }

    // --- shape --------------------------------------------------------------------------------------------------

    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return VoxelShape.BLOCK;
    }

    public VoxelShape getCollisionShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.props.collision ? this.getShape(state, level, pos) : VoxelShape.EMPTY;
    }

    private Vec3d shift(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.getOffsetType() == EnumOffsetType.NONE ? Vec3d.ZERO : state.getOffset(level, pos);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.getShape(state, level, pos).bounds().offset(this.shift(state, level, pos));
    }

    @Override
    public @Nullable AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        VoxelShape shape = this.getCollisionShape(state, level, pos);
        return shape.isEmpty() ? NULL_AABB : shape.bounds().offset(this.shift(state, level, pos));
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World level, BlockPos pos, AxisAlignedBB area, List<AxisAlignedBB> boxes, @Nullable Entity entity,
                                      boolean isActualState) {
        Vec3d shift = this.shift(state, level, pos);
        for (AxisAlignedBB box : this.getCollisionShape(state, level, pos).boxes()) {
            addCollisionBoxToList(pos, area, boxes, box.offset(shift));
        }
    }

    @Override
    public @Nullable RayTraceResult collisionRayTrace(IBlockState state, World level, BlockPos pos, Vec3d from, Vec3d to) {
        RayTraceResult nearest = null;
        Vec3d shift = this.shift(state, level, pos);
        for (AxisAlignedBB box : this.getShape(state, level, pos).boxes()) {
            RayTraceResult hit = this.rayTrace(pos, from, to, box.offset(shift));
            if (hit != null && (nearest == null || hit.hitVec.squareDistanceTo(from) < nearest.hitVec.squareDistanceTo(from))) {
                nearest = hit;
            }
        }
        return nearest;
    }

    // --- placement ----------------------------------------------------------------------------------------------

    /** The state to place, or null to refuse. */
    public @Nullable IBlockState getStateForPlacement(BlockItemUseContext context) {
        return this.getDefaultState();
    }

    /** Whether the item can be used on this block to change it, as candles do. */
    public boolean canBeReplaced(IBlockState state, BlockItemUseContext context) {
        return this.isReplaceable(context.level(), context.pos());
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        return true;
    }

    // --- changes around -----------------------------------------------------------------------------------------

    /** The state after a change of the block at this side. Air breaks the block. */
    public IBlockState updateShape(IBlockState state, EnumFacing side, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        return state;
    }

    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
    }

    @Override
    public final void neighborChanged(IBlockState state, World level, BlockPos pos, Block neighbor, BlockPos from) {
        IBlockState now = state;
        BlockPos way = from.subtract(pos);
        if (Math.abs(way.getX()) + Math.abs(way.getY()) + Math.abs(way.getZ()) == 1) {
            now = this.updateShape(state, EnumFacing.getFacingFromVector(way.getX(), way.getY(), way.getZ()), level.getBlockState(from), level, pos, from);
        }
        if (C.isAir(now)) {
            level.destroyBlock(pos, true);
            return;
        }
        if (now != state) {
            level.setBlockState(pos, now, 3);
        }
        this.neighborChanged(now, level, pos, neighbor, from, false);
    }

    public void onPlace(IBlockState state, World level, BlockPos pos, IBlockState old, boolean moved) {
    }

    @Override
    public void onBlockAdded(World level, BlockPos pos, IBlockState state) {
        this.onPlace(state, level, pos, Blocks.AIR.getDefaultState(), false);
    }

    public void onRemove(IBlockState state, World level, BlockPos pos, IBlockState next, boolean moved) {
        super.breakBlock(level, pos, state);
    }

    @Override
    public void breakBlock(World level, BlockPos pos, IBlockState state) {
        this.onRemove(state, level, pos, level.getBlockState(pos), false);
    }

    // --- time ---------------------------------------------------------------------------------------------------

    public boolean isRandomlyTicking(IBlockState state) {
        return this.props.randomTicks;
    }

    @Override
    public boolean getTickRandomly() {
        return this.isRandomlyTicking(this.getDefaultState());
    }

    public void tick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
    }

    public void randomTick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        this.tick(state, level, pos, random);
    }

    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (level instanceof WorldServer server) {
            this.tick(state, server, pos, random);
        }
    }

    @Override
    public void randomTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (level instanceof WorldServer server) {
            this.randomTick(state, server, pos, random);
        }
    }

    // --- use ----------------------------------------------------------------------------------------------------

    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        return EnumActionResult.PASS;
    }

    @Override
    public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float x, float y,
                                    float z) {
        Vec3d hit = new Vec3d(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
        return this.use(state, level, pos, player, hand, new RayTraceResult(hit, facing, pos)) != EnumActionResult.PASS;
    }
}
