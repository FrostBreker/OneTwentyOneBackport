package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.block.BlockCopperBulb;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

public class EntityWindCharge extends EntityThrowable {
    private int life = 0;

    public EntityWindCharge(World worldIn) { super(worldIn); }
    public EntityWindCharge(World worldIn, EntityLivingBase throwerIn) { super(worldIn, throwerIn); }

    @Override protected float getGravityVelocity() { return 0.0F; }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (++life > 100) this.setDead();
        if (world.isRemote && ticksExisted % 2 == 0) {
            world.spawnParticle(EnumParticleTypes.CLOUD, posX, posY, posZ, 0, 0, 0);
        }
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (result.entityHit instanceof EntityLivingBase && result.entityHit != this.getThrower()) {
            result.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 1.0F);
        }
        if (!this.world.isRemote) {
            explodeWindBurst(result.hitVec != null ? result.hitVec : new Vec3d(posX, posY, posZ));
            this.setDead();
        }
    }

    private void explodeWindBurst(Vec3d center) {
        double radius = 2.6;
        List<EntityLivingBase> list = world.getEntitiesWithinAABB(EntityLivingBase.class,
                new AxisAlignedBB(center.x - radius, center.y - radius, center.z - radius,
                        center.x + radius, center.y + radius, center.z + radius));
        for (EntityLivingBase target : list) {
            Vec3d diff = new Vec3d(target.posX - center.x, (target.posY + target.height * 0.5) - center.y, target.posZ - center.z);
            double dist = Math.max(diff.length(), 0.2);
            if (dist <= radius) {
                double strength = (1.0 - (dist / radius)) * 1.15;
                Vec3d dir = diff.normalize();
                boolean isOwner = target == this.getThrower();
                double boostY = isOwner ? Math.max(0.75, dir.y * strength + 0.55) : Math.max(0.45, dir.y * strength + 0.35);
                target.motionX += dir.x * strength * 0.9;
                target.motionY += boostY;
                target.motionZ += dir.z * strength * 0.9;
                target.velocityChanged = true;
                if (isOwner) target.fallDistance = 0.0F;
            }
        }

        BlockPos origin = new BlockPos(center);
        for (BlockPos p : BlockPos.getAllInBox(origin.add(-1, -1, -1), origin.add(1, 1, 1))) {
            IBlockState st = world.getBlockState(p);
            if (st.getBlock() instanceof BlockCopperBulb) {
                world.setBlockState(p, st.cycleProperty(BlockCopperBulb.LIT), 3);
            } else if (st.getBlock() instanceof BlockTrapDoor && st.getBlock() != net.minecraft.init.Blocks.IRON_TRAPDOOR) {
                world.setBlockState(p, st.cycleProperty(BlockTrapDoor.OPEN), 3);
            } else if (st.getBlock() instanceof BlockFenceGate) {
                world.setBlockState(p, st.cycleProperty(BlockFenceGate.OPEN), 3);
            } else if (st.getBlock() instanceof BlockLever) {
                world.setBlockState(p, st.cycleProperty(BlockLever.POWERED), 3);
            } else if (st.getBlock() instanceof BlockDoor && st.getBlock() != net.minecraft.init.Blocks.IRON_DOOR) {
                ((BlockDoor) st.getBlock()).toggleDoor(world, p, !st.getValue(BlockDoor.OPEN));
            }
        }

        world.playSound(null, origin, ModSounds.WIND_CHARGE_BURST, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        if (world instanceof WorldServer) {
            WorldServer ws = (WorldServer) world;
            ws.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, center.x, center.y, center.z, 3, 0.2, 0.2, 0.2, 0.05);
            ws.spawnParticle(EnumParticleTypes.CLOUD, center.x, center.y, center.z, 12, 0.6, 0.4, 0.6, 0.15);
        }
    }
}
