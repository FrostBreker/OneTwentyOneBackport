package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Vanilla 1.21 potion effect triggers: Wind Charged, Weaving, Oozing, and Infested.
 */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PotionEffects121Events {
    private PotionEffects121Events() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;

        // Wind Charged: wind burst on death
        if (entity.hasEffect(ModEffects.WIND_CHARGED.get())) {
            Vec3 center = entity.position().add(0, entity.getBbHeight() * 0.5, 0);
            double radius = 3.5;
            List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(center.x - radius, center.y - radius, center.z - radius,
                            center.x + radius, center.y + radius, center.z + radius),
                    e -> e.isAlive() && e != entity);
            for (LivingEntity target : nearby) {
                Vec3 diff = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(center);
                double dist = Math.max(diff.length(), 0.2);
                if (dist <= radius) {
                    double strength = (1.0 - dist / radius) * 1.2;
                    Vec3 dir = diff.normalize();
                    target.setDeltaMovement(target.getDeltaMovement().add(dir.x * strength, Math.max(0.5, dir.y * strength + 0.4), dir.z * strength));
                    target.hurtMarked = true;
                }
            }
            level.playSound(null, entity.blockPosition(), ModSounds.WIND_CHARGE_BURST.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 14, 0.7, 0.5, 0.7, 0.15);
        }

        // Weaving: place 2-3 cobwebs on death
        if (entity.hasEffect(ModEffects.WEAVING.get())) {
            if (entity instanceof Player || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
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

        // Oozing: spawn 2 medium slimes on death (not on slimes)
        if (entity.hasEffect(ModEffects.OOZING.get()) && !(entity instanceof Slime)) {
            for (int i = 0; i < 2; i++) {
                Slime slime = EntityType.SLIME.create(level);
                if (slime != null) {
                    slime.setSize(2, true);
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
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;

        // Infested: 10% chance to spawn 1-2 silverfish when hurt
        if (entity.hasEffect(ModEffects.INFESTED.get()) && !(entity instanceof Silverfish) && level.random.nextFloat() < 0.10F) {
            int count = 1 + level.random.nextInt(2);
            for (int i = 0; i < count; i++) {
                Silverfish sf = EntityType.SILVERFISH.create(level);
                if (sf != null) {
                    sf.moveTo(entity.getX(), entity.getY() + 0.5, entity.getZ(), level.random.nextFloat() * 360.0F, 0.0F);
                    sf.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.4, 0.25, (level.random.nextDouble() - 0.5) * 0.4);
                    level.addFreshEntity(sf);
                }
            }
        }
    }
}
