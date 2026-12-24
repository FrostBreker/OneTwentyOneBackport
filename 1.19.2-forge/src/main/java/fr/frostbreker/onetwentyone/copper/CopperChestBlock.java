package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluids;

/** A copper chest. Two of any age join into one large chest, which takes the least oxidized age and loses its wax if only one half has it. */
public class CopperChestBlock extends ChestBlock {
    private final WeatherState age;

    public CopperChestBlock(WeatherState age, Properties properties) {
        super(properties, () -> BlockEntityType.CHEST);
        this.age = age;
    }

    public WeatherState getOxidation() {
        return this.age;
    }

    public boolean isWaxed() {
        return true;
    }

    /** The sound of this chest in place of the one of a wooden chest. */
    public SoundEvent getSound(SoundEvent wooden) {
        boolean open = wooden == SoundEvents.CHEST_OPEN;
        return switch (this.age) {
            case WEATHERED -> (open ? ModSounds.COPPER_CHEST_WEATHERED_OPEN : ModSounds.COPPER_CHEST_WEATHERED_CLOSE).get();
            case OXIDIZED -> (open ? ModSounds.COPPER_CHEST_OXIDIZED_OPEN : ModSounds.COPPER_CHEST_OXIDIZED_CLOSE).get();
            default -> (open ? ModSounds.COPPER_CHEST_OPEN : ModSounds.COPPER_CHEST_CLOSE).get();
        };
    }

    private static Direction partnerFacing(BlockGetter level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos.relative(side));
        return state.getBlock() instanceof CopperChestBlock && state.getValue(TYPE) == ChestType.SINGLE ? state.getValue(FACING) : null;
    }

    private static ChestType typeFor(BlockGetter level, BlockPos pos, Direction facing) {
        if (facing == partnerFacing(level, pos, facing.getClockWise())) {
            return ChestType.LEFT;
        }
        return facing == partnerFacing(level, pos, facing.getCounterClockWise()) ? ChestType.RIGHT : ChestType.SINGLE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getHorizontalDirection().getOpposite();
        Direction clicked = context.getClickedFace();
        ChestType type = ChestType.SINGLE;
        if (context.isSecondaryUseActive()) {
            Direction partner = clicked.getAxis().isHorizontal() ? partnerFacing(level, pos, clicked.getOpposite()) : null;
            if (partner != null && partner.getAxis() != clicked.getAxis()) {
                facing = partner;
                type = partner.getCounterClockWise() == clicked.getOpposite() ? ChestType.RIGHT : ChestType.LEFT;
            }
        } else {
            type = typeFor(level, pos, facing);
        }
        BlockState state = this.defaultBlockState().setValue(FACING, facing).setValue(TYPE, type).setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        return joined(state, level, pos);
    }

    /** The state of a chest made from a copper block by a golem, turned to the given side. */
    BlockState stateInPlace(Level level, BlockPos pos, Direction facing) {
        return joined(this.defaultBlockState().setValue(FACING, facing).setValue(TYPE, typeFor(level, pos, facing)), level, pos);
    }

    private static Block unwaxed(CopperChestBlock block) {
        return CopperWeatheringHelper.getUnwaxed(block).orElse(block);
    }

    private static BlockState joined(BlockState state, Level level, BlockPos pos) {
        if (state.getValue(TYPE) != ChestType.SINGLE && state.getBlock() instanceof CopperChestBlock mine
                && level.getBlockState(pos.relative(getConnectedDirection(state))).getBlock() instanceof CopperChestBlock other) {
            CopperChestBlock youngest = mine.age.ordinal() <= other.age.ordinal() ? mine : other;
            return (mine.isWaxed() == other.isWaxed() ? youngest : unwaxed(youngest)).withPropertiesOf(state);
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (neighbor.getBlock() instanceof CopperChestBlock && side.getAxis().isHorizontal()) {
            ChestType type = neighbor.getValue(TYPE);
            if (state.getValue(TYPE) == ChestType.SINGLE && type != ChestType.SINGLE && state.getValue(FACING) == neighbor.getValue(FACING)
                    && getConnectedDirection(neighbor) == side.getOpposite()) {
                return neighbor.getBlock().withPropertiesOf(state).setValue(TYPE, type.getOpposite());
            }
            return state.getValue(TYPE) != ChestType.SINGLE && getConnectedDirection(state) == side ? neighbor.getBlock().withPropertiesOf(state) : state;
        }
        return state.getValue(TYPE) != ChestType.SINGLE && getConnectedDirection(state) == side ? state.setValue(TYPE, ChestType.SINGLE) : state;
    }

    /** The content stays when the chest only changes of age or of wax. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!(next.getBlock() instanceof CopperChestBlock)) {
            super.onRemove(state, level, pos, next, moved);
        }
    }
}
