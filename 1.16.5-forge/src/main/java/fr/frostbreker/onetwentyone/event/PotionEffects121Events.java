package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.SilverfishEntity;
import net.minecraft.entity.monster.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PotionEffects121Events {
    private PotionEffects121Events() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (!(entity.level instanceof ServerWorld)) return;
        ServerWorld level = (ServerWorld) entity.level;

        if (entity.hasEffect(ModEffects.WIND_CHARGED.get())) {
            Vector3d center = entity.position().add(0, entity.getBbHeight() * 0.5, 0);
            double radius = 3.5;
            List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                    new AxisAlignedBB(center.x - radius, center.y - radius, center.z - radius,
                            center.x + radius, center.y + radius, center.z + radius),
                    e -> e.isAlive() && e != entity);
            for (LivingEntity target : nearby) {
                Vector3d diff = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(center);
                double dist = Math.max(diff.length(), 0.2);
                if (dist <= radius) {
                    double strength = (1.0 - dist / radius) * 1.2;
                    Vector3d dir = diff.normalize();
                    target.setDeltaMovement(target.getDeltaMovement().add(dir.x * strength, Math.max(0.5, dir.y * strength + 0.4), dir.z * strength));
                    target.hurtMarked = true;
                }
            }
            level.playSound(null, entity.blockPosition(), ModSounds.WIND_CHARGE_BURST.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 14, 0.7, 0.5, 0.7, 0.15);
        }

        if (entity.hasEffect(ModEffects.WEAVING.get())) {
            if (entity instanceof PlayerEntity || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                int count = 2 + level.random.nextInt(2);
                BlockPos base = entity.blockPosition();
                int placed = 0;
                for (int tries = 0; tries < 12 && placed < count; tries++) {
                    BlockPos p = base.offset(level.random.nextInt(3) - 1, level.random.nextInt(2), level.random.nextInt(3) - 1);
                    if (level.isEmptyBlock(p)) {
                        level.setBlock(p, Blocks.COBWEB.defaultBlockState(), 3);
                        placed++;
                    }
                }
            }
        }

        if (entity.hasEffect(ModEffects.OOZING.get()) && !(entity instanceof SlimeEntity)) {
            for (int i = 0; i < 2; i++) {
                SlimeEntity slime = EntityType.SLIME.create(level);
                if (slime != null) {
                    net.minecraft.nbt.CompoundNBT nbt = new net.minecraft.nbt.CompoundNBT();
                    nbt.putInt("Size", 1);
                    slime.readAdditionalSaveData(nbt);
                    slime.moveTo(entity.getX() + (level.random.nextDouble() - 0.5) * 0.6,
                            entity.getY() + 0.2,
                            entity.getZ() + (level.random.nextDouble() - 0.5) * 0.6,
                            level.random.nextFloat() * 360.0F, 0.0F);
                    level.addFreshEntity(slime);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (!(entity.level instanceof ServerWorld)) return;
        ServerWorld level = (ServerWorld) entity.level;

        if (entity.hasEffect(ModEffects.INFESTED.get()) && !(entity instanceof SilverfishEntity) && level.random.nextFloat() < 0.10F) {
            int count = 1 + level.random.nextInt(2);
            for (int i = 0; i < count; i++) {
                SilverfishEntity sf = EntityType.SILVERFISH.create(level);
                if (sf != null) {
                    sf.moveTo(entity.getX(), entity.getY() + 0.5, entity.getZ(), level.random.nextFloat() * 360.0F, 0.0F);
                    sf.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.4, 0.25, (level.random.nextDouble() - 0.5) * 0.4);
                    level.addFreshEntity(sf);
                }
            }
        }
    }
}
