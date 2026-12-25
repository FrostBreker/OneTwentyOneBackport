package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;

/** An iron golem also offers its poppy to a copper golem, which puts it on its antenna. */
public class GiveFlowerGoal extends EntityAIBase {
    private static final int TIME = 400;
    private final EntityIronGolem golem;
    private @Nullable CopperGolem friend;
    private int time;

    public GiveFlowerGoal(EntityIronGolem golem) {
        this.golem = golem;
        this.setMutexBits(3);
    }

    private AxisAlignedBB reach() {
        return this.golem.getEntityBoundingBox().grow(6.0D, 2.0D, 6.0D);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.golem.world.isDaytime() || this.golem.getRNG().nextInt(8000) != 0) {
            return false;
        }
        this.friend = (CopperGolem) this.golem.world.findNearestEntityWithinAABB(CopperGolem.class, this.reach(), this.golem);
        return this.friend != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.time > 0;
    }

    @Override
    public void startExecuting() {
        this.time = TIME;
        this.golem.setHoldingRose(true);
    }

    @Override
    public void updateTask() {
        this.golem.getLookHelper().setLookPositionWithEntity(this.friend, 30.0F, 30.0F);
        this.time--;
    }

    @Override
    public void resetTask() {
        this.golem.setHoldingRose(false);
        CopperGolem given = this.friend;
        this.friend = null;
        if (given != null && this.time == 0 && given.isEntityAlive() && given.getAntennaItem().isEmpty() && this.reach().intersects(given.getEntityBoundingBox())) {
            given.setAntennaItem(new ItemStack(Blocks.RED_FLOWER));
        }
    }

    /** Gives every iron golem this goal. */
    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
    public static final class Adder {
        private Adder() {
        }

        @SubscribeEvent
        public static void onJoin(EntityJoinWorldEvent event) {
            if (!event.getWorld().isRemote && event.getEntity() instanceof EntityIronGolem golem) {
                golem.tasks.addTask(5, new GiveFlowerGoal(golem));
            }
        }
    }
}
