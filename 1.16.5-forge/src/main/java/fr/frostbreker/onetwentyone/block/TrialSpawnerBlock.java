package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockReader;

import javax.annotation.Nullable;

public class TrialSpawnerBlock extends Block {
    public enum TrialState implements IStringSerializable {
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
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new TrialSpawnerBlockEntity();
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(TRIAL_STATE, OMINOUS);
    }
}
