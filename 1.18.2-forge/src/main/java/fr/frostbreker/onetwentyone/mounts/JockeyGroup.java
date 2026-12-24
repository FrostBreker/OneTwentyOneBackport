package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;

/** The monsters that come on a mount. */
public final class JockeyGroup extends Zombie.ZombieGroupData {
    private boolean tried;

    private JockeyGroup(Zombie.ZombieGroupData group, boolean tried) {
        super(group.isBaby, group.canSpawnJockey);
        this.tried = tried;
    }

    public static SpawnGroupData mountHusk(Zombie husk, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data) {
        if (!MountsOfMayhem.isEnabled() || !(data instanceof Zombie.ZombieGroupData zombies)) {
            return data;
        }
        JockeyGroup group = data instanceof JockeyGroup known ? known : new JockeyGroup(zombies, reason != MobSpawnType.NATURAL);
        if (!group.tried && level.noCollision(MountsOfMayhem.CAMEL_HUSK.get().getAABB(husk.getBlockX() + 0.5D, husk.getBlockY(), husk.getBlockZ() + 0.5D))) {
            group.tried = true;
            CamelHusk camel = level.getRandom().nextFloat() < 0.1F ? MountsOfMayhem.CAMEL_HUSK.get().create(husk.level) : null;
            if (camel != null) {
                husk.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
                camel.moveTo(husk.getX(), husk.getY(), husk.getZ(), husk.getYRot(), 0.0F);
                camel.finalizeSpawn(level, difficulty, reason, null, null);
                husk.startRiding(camel, true);
                level.addFreshEntity(camel);
                Parched archer = MountsOfMayhem.PARCHED.get().create(husk.level);
                if (archer != null) {
                    archer.moveTo(husk.getX(), husk.getY(), husk.getZ(), husk.getYRot(), 0.0F);
                    archer.finalizeSpawn(level, difficulty, reason, null, null);
                    archer.startRiding(camel);
                    level.addFreshEntity(archer);
                }
            }
        }
        return group;
    }

    public static void mountDrowned(Drowned drowned, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason) {
        if ((reason == MobSpawnType.NATURAL || reason == MobSpawnType.STRUCTURE) && MountsOfMayhem.isEnabled() && drowned.getMainHandItem().is(Items.TRIDENT)
                && level.getRandom().nextBoolean() && !drowned.isBaby() && Biome.getBiomeCategory(level.getBiome(drowned.blockPosition())) != Biome.BiomeCategory.RIVER) {
            ZombieNautilus mount = MountsOfMayhem.ZOMBIE_NAUTILUS.get().create(drowned.level);
            if (mount != null) {
                if (reason == MobSpawnType.STRUCTURE) {
                    mount.setPersistenceRequired();
                }
                mount.moveTo(drowned.getX(), drowned.getY(), drowned.getZ(), drowned.getYRot(), 0.0F);
                mount.finalizeSpawn(level, difficulty, reason, null, null);
                drowned.startRiding(mount);
                level.addFreshEntity(mount);
            }
        }
    }
}
