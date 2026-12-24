package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HangingSignBlockEntity extends SignBlockEntity {
    public HangingSignBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return PaleGarden.HANGING_SIGN_ENTITY.get();
    }
}
