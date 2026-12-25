package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

/** Sheep also eat ferns and dry grass. */
public class EatPlantGoal extends EntityAIBase {
    private static final byte EATS = 10;
    private static final int DURATION = 40;
    private final EntitySheep sheep;
    private int timer;

    public EatPlantGoal(EntitySheep sheep) {
        this.sheep = sheep;
        this.setMutexBits(7);
    }

    private boolean isOnPlant() {
        IBlockState state = this.sheep.world.getBlockState(new BlockPos(this.sheep));
        // The grass is already a meal in this version.
        return C.is(state, SpringToLife.EDIBLE_FOR_SHEEP)
                && !(state.getBlock() == Blocks.TALLGRASS && state.getValue(BlockTallGrass.TYPE) == BlockTallGrass.EnumType.GRASS);
    }

    @Override
    public boolean shouldExecute() {
        return this.sheep.getRNG().nextInt(this.sheep.isChild() ? 50 : 1000) == 0 && this.isOnPlant();
    }

    @Override
    public void startExecuting() {
        this.timer = DURATION;
        this.sheep.world.setEntityState(this.sheep, EATS);
        this.sheep.getNavigator().clearPath();
    }

    @Override
    public void resetTask() {
        this.timer = 0;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.timer > 0;
    }

    @Override
    public void updateTask() {
        this.timer = Math.max(0, this.timer - 1);
        if (this.timer == 4 && this.isOnPlant()) {
            if (this.sheep.world.getGameRules().getBoolean("mobGriefing")) {
                this.sheep.world.destroyBlock(new BlockPos(this.sheep), false);
            }
            this.sheep.eatGrassBonus();
        }
    }
}
