package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.biome.Biome;

/** The monsters that come on a mount. */
public final class JockeyGroup extends ZombieEntity.GroupData {
    private boolean tried;

    private JockeyGroup(ZombieEntity.GroupData group, boolean tried) {
        super(group.isBaby, group.canSpawnJockey);
        this.tried = tried;
    }

    public static ILivingEntityData mountHusk(ZombieEntity husk, IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData data) {
        if (!MountsOfMayhem.isEnabled() || !(data instanceof ZombieEntity.GroupData zombies)) {
            return data;
        }
        JockeyGroup group = data instanceof JockeyGroup known ? known : new JockeyGroup(zombies, reason != SpawnReason.NATURAL);
        if (!group.tried && level.noCollision(MountsOfMayhem.CAMEL_HUSK.get().getAABB(husk.blockPosition().getX() + 0.5D, husk.blockPosition().getY(), husk.blockPosition().getZ() + 0.5D))) {
            group.tried = true;
            CamelHusk camel = level.getRandom().nextFloat() < 0.1F ? MountsOfMayhem.CAMEL_HUSK.get().create(husk.level) : null;
            if (camel != null) {
                husk.setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
                camel.moveTo(husk.getX(), husk.getY(), husk.getZ(), husk.yRot, 0.0F);
                camel.finalizeSpawn(level, difficulty, reason, null, null);
                husk.startRiding(camel, true);
                level.addFreshEntity(camel);
                Parched archer = MountsOfMayhem.PARCHED.get().create(husk.level);
                if (archer != null) {
                    archer.moveTo(husk.getX(), husk.getY(), husk.getZ(), husk.yRot, 0.0F);
                    archer.finalizeSpawn(level, difficulty, reason, null, null);
                    archer.startRiding(camel);
                    level.addFreshEntity(archer);
                }
            }
        }
        return group;
    }

    public static void mountDrowned(DrownedEntity drowned, IServerWorld level, DifficultyInstance difficulty, SpawnReason reason) {
        if ((reason == SpawnReason.NATURAL || reason == SpawnReason.STRUCTURE) && MountsOfMayhem.isEnabled() && Later.is(drowned.getMainHandItem(), Items.TRIDENT)
                && level.getRandom().nextBoolean() && !drowned.isBaby() && level.getBiome(drowned.blockPosition()).getBiomeCategory() != Biome.Category.RIVER) {
            ZombieNautilus mount = MountsOfMayhem.ZOMBIE_NAUTILUS.get().create(drowned.level);
            if (mount != null) {
                if (reason == SpawnReason.STRUCTURE) {
                    mount.setPersistenceRequired();
                }
                mount.moveTo(drowned.getX(), drowned.getY(), drowned.getZ(), drowned.yRot, 0.0F);
                mount.finalizeSpawn(level, difficulty, reason, null, null);
                drowned.startRiding(mount);
                level.addFreshEntity(mount);
            }
        }
    }
}
