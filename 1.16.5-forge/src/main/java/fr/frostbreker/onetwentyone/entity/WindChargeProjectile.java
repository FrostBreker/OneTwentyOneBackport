package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.AbstractButtonBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileItemEntity;
import net.minecraft.item.Item;
import net.minecraft.network.IPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.List;

public class WindChargeProjectile extends ProjectileItemEntity {
    private int lifeTicks = 0;

    public WindChargeProjectile(EntityType<? extends WindChargeProjectile> type, World level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public WindChargeProjectile(World level, LivingEntity shooter) {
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
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (++lifeTicks > 100) this.remove();
        if (this.level.isClientSide && this.tickCount % 2 == 0) {
            this.level.addParticle(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityRayTraceResult result) {
        super.onHitEntity(result);
        Entity hit = result.getEntity();
        Entity owner = this.getOwner();
        if (hit instanceof LivingEntity && hit != owner) {
            hit.hurt(DamageSource.thrown(this, owner), 1.0F);
        }
    }

    @Override
    protected void onHit(RayTraceResult result) {
        super.onHit(result);
        if (!this.level.isClientSide) {
            this.explodeWindBurst(result.getLocation());
            this.remove();
        }
    }

    private void explodeWindBurst(Vector3d center) {
        if (!(this.level instanceof ServerWorld)) return;
        ServerWorld serverLevel = (ServerWorld) this.level;

        double radius = 2.6;
        AxisAlignedBB area = new AxisAlignedBB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);

        List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive);
        for (LivingEntity target : entities) {
            Vector3d diff = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(center);
            double dist = Math.max(diff.length(), 0.2);
            if (dist <= radius) {
                double strength = (1.0 - (dist / radius)) * 1.15;
                Vector3d dir = diff.normalize();
                boolean isOwner = target == this.getOwner();
                double boostY = isOwner ? Math.max(0.75, dir.y * strength + 0.55) : Math.max(0.45, dir.y * strength + 0.35);
                target.setDeltaMovement(target.getDeltaMovement().add(dir.x * strength * 0.9, boostY, dir.z * strength * 0.9));
                target.hurtMarked = true;
                if (isOwner) target.fallDistance = 0.0F;
            }
        }

        BlockPos origin = new BlockPos(center);
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-1, -1, -1), origin.offset(1, 1, 1))) {
            BlockState state = serverLevel.getBlockState(pos);
            if (state.getBlock() instanceof DoorBlock && state.getBlock() != net.minecraft.block.Blocks.IRON_DOOR) {
                ((DoorBlock) state.getBlock()).setOpen(serverLevel, state, pos, !state.getValue(DoorBlock.OPEN));
            } else if (state.getBlock() instanceof TrapDoorBlock && state.getBlock() != net.minecraft.block.Blocks.IRON_TRAPDOOR) {
                serverLevel.setBlock(pos, state.cycle(TrapDoorBlock.OPEN), 3);
            } else if (state.getBlock() instanceof FenceGateBlock) {
                serverLevel.setBlock(pos, state.cycle(FenceGateBlock.OPEN), 3);
            } else if (state.getBlock() instanceof LeverBlock) {
                ((LeverBlock) state.getBlock()).pull(state, serverLevel, pos);
            } else if (state.getBlock() instanceof CopperBulbBlock) {
                serverLevel.setBlock(pos, state.cycle(CopperBulbBlock.LIT), 3);
            } else if (state.getBlock() instanceof AbstractButtonBlock && !state.getValue(AbstractButtonBlock.POWERED)) {
                ((AbstractButtonBlock) state.getBlock()).press(state, serverLevel, pos);
            }
        }

        serverLevel.playSound(null, origin, ModSounds.WIND_CHARGE_BURST.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
        serverLevel.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 2, 0.2, 0.2, 0.2, 0.02);
        serverLevel.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 12, 0.6, 0.4, 0.6, 0.15);
    }
}
