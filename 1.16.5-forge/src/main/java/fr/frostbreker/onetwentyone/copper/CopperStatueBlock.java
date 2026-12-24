package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.pathfinding.PathType;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tags.FluidTags;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

import java.util.Locale;

/** A copper golem that has turned into a statue. A click changes its pose, which a comparator reads. */
public class CopperStatueBlock extends ContainerBlock implements IWaterLoggable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Pose> POSE = EnumProperty.create("copper_golem_pose", Pose.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 14.0D, 13.0D);

    private final WeatherState age;

    public CopperStatueBlock(WeatherState age, Properties properties) {
        super(properties);
        this.age = age;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POSE, Pose.STANDING).setValue(WATERLOGGED, false));
    }

    public WeatherState getOxidation() {
        return this.age;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, POSE, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (stack.hasCustomHoverName() && level.getBlockEntity(pos) instanceof CopperStatueBlockEntity statue) {
            statue.setCustomName(stack.getHoverName());
        }
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (Later.isAxe(player.getItemInHand(hand))) {
            return ActionResultType.PASS;
        }
        if (!level.isClientSide) {
            level.playSound(null, pos, ModSounds.COPPER_GOLEM_BECOME_STATUE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, state.cycle(POSE), 3);
            GameEvent.post(level, player, GameEvent.BLOCK_CHANGE, pos);
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public TileEntity newBlockEntity(IBlockReader level) {
        return new CopperStatueBlockEntity();
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.DESTROY;
    }

    /** The name stays when the statue only changes of age or of wax. */
    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState next, boolean moved) {
        if (!(next.getBlock() instanceof CopperStatueBlock)) {
            level.updateNeighbourForOutputSignal(pos, this);
            super.onRemove(state, level, pos, next, moved);
        }
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        return state.getValue(POSE).ordinal() + 1;
    }

    @Override
    public ItemStack getPickBlock(BlockState state, RayTraceResult target, IBlockReader level, BlockPos pos, PlayerEntity player) {
        ItemStack stack = withPose(new ItemStack(this), state.getValue(POSE));
        if (level.getBlockEntity(pos) instanceof CopperStatueBlockEntity statue && statue.hasCustomName()) {
            stack.setHoverName(statue.getCustomName());
        }
        return stack;
    }

    static ItemStack withPose(ItemStack stack, Pose pose) {
        CompoundNBT tag = new CompoundNBT();
        tag.putString(POSE.getName(), pose.getSerializedName());
        stack.addTagElement("BlockStateTag", tag);
        return stack;
    }

    public static Pose poseOf(ItemStack stack) {
        CompoundNBT tag = stack.getTagElement("BlockStateTag");
        return tag == null ? Pose.STANDING : POSE.getValue(tag.getString(POSE.getName())).orElse(Pose.STANDING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader level, BlockPos pos, PathType type) {
        return type == PathType.WATER && state.getFluidState().is(FluidTags.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            Later.scheduleTick(level, pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, side, neighbor, level, pos, neighborPos);
    }

    public enum Pose implements IStringSerializable {
        STANDING, SITTING, RUNNING, STAR;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
