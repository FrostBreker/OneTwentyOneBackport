package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import javax.annotation.Nullable;

/**
 * Minecraft 1.21 Trial Spawner: spawns waves of mobs scaling with nearby players,
 * supports Ominous mode, ejects Trial Keys & loot on completion, then enters cooldown.
 */
public class TrialSpawnerBlock extends BaseEntityBlock {
    public enum TrialState implements StringRepresentable {
        INACTIVE("inactive"),
        ACTIVE("active"),
        EJECTING("ejecting_reward"),
        COOLDOWN("cooldown");

        private final String name;

        TrialState(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<TrialState> TRIAL_STATE = EnumProperty.create("trial_spawner_state", TrialState.class);
    public static final BooleanProperty OMINOUS = BooleanProperty.create("ominous");

    public TrialSpawnerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(TRIAL_STATE, TrialState.INACTIVE)
                .setValue(OMINOUS, false));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrialSpawnerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.TRIAL_SPAWNER.get(), TrialSpawnerBlockEntity::serverTick);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIAL_STATE, OMINOUS);
    }
}
