package fr.frostbreker.onetwentyone.mounts;

import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import java.util.Map;
import java.util.WeakHashMap;

/** The monsters that come on a mount. */
public final class JockeyGroup {
    private static final float CHANCE = 0.1F;
    /** The mobs of one group come in the same tick, near each other. */
    private static final double GROUP = 24.0D;
    private static final Map<World, long[]> LAST = new WeakHashMap<>();

    private JockeyGroup() {
    }

    /** One group of husks in ten comes with a camel husk. Only the first husk of a group tries. */
    public static void mountHusk(EntityHusk husk) {
        World level = husk.world;
        long[] last = LAST.get(level);
        if (last != null && last[0] == level.getTotalWorldTime() && husk.getDistanceSq(last[1], last[2], last[3]) < GROUP * GROUP) {
            return;
        }
        CamelHusk camel = new CamelHusk(level);
        camel.setLocationAndAngles(husk.posX, husk.posY, husk.posZ, husk.rotationYaw, 0.0F);
        if (!level.getCollisionBoxes(camel, camel.getEntityBoundingBox()).isEmpty()) {
            return;
        }
        LAST.put(level, new long[]{level.getTotalWorldTime(), (long) husk.posX, (long) husk.posY, (long) husk.posZ});
        if (level.rand.nextFloat() < CHANCE) {
            ride(husk, camel);
        }
    }

    /** Puts a husk with a spear and a parched on a camel. */
    public static void ride(EntityHusk husk, CamelHusk camel) {
        World level = husk.world;
        DifficultyInstance difficulty = level.getDifficultyForLocation(new BlockPos(husk));
        husk.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
        camel.onInitialSpawn(difficulty, null);
        level.spawnEntity(camel);
        husk.startRiding(camel, true);
        Parched archer = new Parched(level);
        archer.setLocationAndAngles(husk.posX, husk.posY, husk.posZ, husk.rotationYaw, 0.0F);
        archer.onInitialSpawn(difficulty, null);
        level.spawnEntity(archer);
        archer.startRiding(camel);
    }

    /** The zombie horse of the night has a rider with a spear. */
    public static void mountZombie(ZombieHorse horse) {
        EntityZombie rider = new EntityZombie(horse.world);
        rider.setLocationAndAngles(horse.posX, horse.posY, horse.posZ, horse.rotationYaw, 0.0F);
        rider.onInitialSpawn(horse.world.getDifficultyForLocation(new BlockPos(horse)), null);
        rider.setChild(false);
        rider.dismountRidingEntity();
        rider.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
        horse.world.spawnEntity(rider);
        rider.startRiding(horse, true);
    }
}
