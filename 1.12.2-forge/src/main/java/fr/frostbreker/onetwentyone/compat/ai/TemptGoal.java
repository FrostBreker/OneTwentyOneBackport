package fr.frostbreker.onetwentyone.compat.ai;

import fr.frostbreker.onetwentyone.common.compat.Tag;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;

import javax.annotation.Nullable;

/** Follows a player who holds an item of a tag. The goal of the game knows only a list of items. */
public class TemptGoal extends EntityAIBase {
    private static final double SIGHT = 10.0D;
    private static final double CLOSE = 6.25D;
    private final EntityCreature mob;
    private final double speed;
    private final Tag<Item> food;
    private @Nullable EntityPlayer player;
    private int pause;

    public TemptGoal(EntityCreature mob, double speed, Tag<Item> food) {
        this.mob = mob;
        this.speed = speed;
        this.food = food;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (this.pause > 0) {
            this.pause--;
            return false;
        }
        this.player = this.mob.world.getClosestPlayerToEntity(this.mob, SIGHT);
        return this.player != null && (this.food.contains(this.player.getHeldItemMainhand()) || this.food.contains(this.player.getHeldItemOffhand()));
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.shouldExecute();
    }

    @Override
    public void resetTask() {
        this.player = null;
        this.mob.getNavigator().clearPath();
        this.pause = Later.halfTicks(100);
    }

    @Override
    public void updateTask() {
        this.mob.getLookHelper().setLookPositionWithEntity(this.player, this.mob.getHorizontalFaceSpeed() + 20, this.mob.getVerticalFaceSpeed());
        if (this.mob.getDistanceSq(this.player) < CLOSE) {
            this.mob.getNavigator().clearPath();
        } else {
            this.mob.getNavigator().tryMoveToEntityLiving(this.player, this.speed);
        }
    }
}
