package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Minecraft 1.21 Wind Charge projectile: flies without gravity, bursts on impact to knock back entities
 * (boosting the thrower for Mace jumps) and toggles nearby interactive blocks.
 */
public class WindChargeProjectile extends ThrowableItemProjectile {
    private int lifeTicks = 0;

    public WindChargeProjectile(EntityType<? extends WindChargeProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public WindChargeProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.WIND_CHARGE.get(), shooter, level);
        this.setNoGravity(true);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.WIND_CHARGE.get();
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (++lifeTicks > 100) {
            this.discard();
        }
        if (this.level.isClientSide && this.tickCount % 2 == 0) {
            this.level.addParticle(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity hit = result.getEntity();
        Entity owner = this.getOwner();
        if (hit instanceof LivingEntity living && hit != owner) {
            living.hurt(DamageSource.thrown(this, owner), 1.0F);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level.isClientSide) {
            this.explodeWindBurst(result.getLocation());
            this.discard();
        }
    }

    private void explodeWindBurst(Vec3 center) {
        Level level = this.level;
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        double radius = 2.6;
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);

        List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive);
        for (LivingEntity target : entities) {
            Vec3 diff = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(center);
            double dist = Math.max(diff.length(), 0.2);
            if (dist <= radius) {
                double strength = (1.0 - (dist / radius)) * 1.15;
                Vec3 dir = diff.normalize();
                boolean isOwner = target == this.getOwner();
                double boostY = isOwner ? Math.max(0.75, dir.y * strength + 0.55) : Math.max(0.45, dir.y * strength + 0.35);
                target.setDeltaMovement(target.getDeltaMovement().add(dir.x * strength * 0.9, boostY, dir.z * strength * 0.9));
                target.hurtMarked = true;
                if (isOwner) {
                    target.fallDistance = 0.0F;
                }
            }
        }

        // Toggle nearby interactive blocks (doors, trapdoors, gates, levers, copper bulbs)
        BlockPos origin = new BlockPos(center);
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-1, -1, -1), origin.offset(1, 1, 1))) {
            BlockState state = serverLevel.getBlockState(pos);
            if (state.getBlock() instanceof DoorBlock door && state.getBlock() != net.minecraft.world.level.block.Blocks.IRON_DOOR) {
                door.setOpen(this.getOwner(), serverLevel, state, pos, !state.getValue(DoorBlock.OPEN));
            } else if (state.getBlock() instanceof TrapDoorBlock && state.getBlock() != net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR) {
                serverLevel.setBlock(pos, state.cycle(TrapDoorBlock.OPEN), 3);
            } else if (state.getBlock() instanceof FenceGateBlock) {
                serverLevel.setBlock(pos, state.cycle(FenceGateBlock.OPEN), 3);
            } else if (state.getBlock() instanceof LeverBlock lever) {
                lever.pull(state, serverLevel, pos);
            } else if (state.getBlock() instanceof CopperBulbBlock) {
                serverLevel.setBlock(pos, state.cycle(CopperBulbBlock.LIT), 3);
            } else if (state.getBlock() instanceof ButtonBlock button && !state.getValue(ButtonBlock.POWERED)) {
                button.press(state, serverLevel, pos);
            }
        }

        serverLevel.playSound(null, origin, ModSounds.WIND_CHARGE_BURST.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        serverLevel.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 2, 0.2, 0.2, 0.2, 0.02);
        serverLevel.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 12, 0.6, 0.4, 0.6, 0.15);
    }
}
