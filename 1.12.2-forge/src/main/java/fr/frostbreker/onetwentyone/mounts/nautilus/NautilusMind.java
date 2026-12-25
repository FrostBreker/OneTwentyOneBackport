package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.ai.RandomSwim;
import fr.frostbreker.onetwentyone.compat.ai.SwimAwayGoal;
import fr.frostbreker.onetwentyone.compat.ai.TemptGoal;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIMate;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.Random;

/** Both nautiluses swim about, follow food, and charge at who hurt them or, now and then, at a hostile of the seas. */
final class NautilusMind {
    static final int ANGER = 400;
    private static final int HUNT_PAUSE = 2400;
    private static final int HUNT_SPREAD = 3600;
    private static final double SIGHT = 16.0D;

    private NautilusMind() {
    }

    static int pause(Random random) {
        return HUNT_PAUSE + random.nextInt(HUNT_SPREAD + 1);
    }

    static void learn(AbstractNautilus nautilus, boolean living) {
        if (living) {
            nautilus.tasks.addTask(0, new SwimAwayGoal(nautilus, 1.6D));
            nautilus.tasks.addTask(1, new EntityAIMate(nautilus, 0.4D));
        }
        nautilus.tasks.addTask(2, new TemptGoal(nautilus, living ? 1.3D : 0.9D, MountsOfMayhem.NAUTILUS_FOOD));
        nautilus.tasks.addTask(3, new NautilusCharge(nautilus, living ? 0.6F : 0.5F));
        nautilus.tasks.addTask(4, new RandomSwim(nautilus, 1.0D));
    }

    static void think(AbstractNautilus nautilus) {
        nautilus.calmDown();
        if (nautilus.getAttackTarget() == null) {
            nautilus.setAttackTarget(findTarget(nautilus));
        }
    }

    private static @Nullable EntityLivingBase findTarget(AbstractNautilus nautilus) {
        if (nautilus.isInLove() || !nautilus.isInWater() || nautilus.isChild() || nautilus.isTamed()) {
            return null;
        }
        EntityLivingBase enemy = nautilus.getEnemy();
        if (enemy != null && enemy.isInWater() && Later.canAttackUnseen(nautilus, enemy)) {
            return enemy;
        }
        if (nautilus.huntPause > 0) {
            return null;
        }
        nautilus.huntPause = pause(nautilus.getRNG());
        return nautilus.getRNG().nextBoolean() ? null : nautilus.world.getEntitiesWithinAABB(EntityLivingBase.class, nautilus.getEntityBoundingBox().grow(SIGHT),
                        entity -> entity.isInWater() && C.is(entity, MountsOfMayhem.NAUTILUS_HOSTILES) && nautilus.canEntityBeSeen(entity)).stream()
                .min(Comparator.comparingDouble(nautilus::getDistanceSq)).orElse(null);
    }
}
