package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class PotionEffects121Events {
    private PotionEffects121Events() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        World world = entity.world;
        if (world.isRemote) return;

        if (entity.isPotionActive(ModEffects.WIND_CHARGED)) {
            Vec3d center = new Vec3d(entity.posX, entity.posY + entity.height * 0.5, entity.posZ);
            double radius = 3.5;
            List<EntityLivingBase> nearby = world.getEntitiesWithinAABB(EntityLivingBase.class,
                    new AxisAlignedBB(center.x - radius, center.y - radius, center.z - radius,
                            center.x + radius, center.y + radius, center.z + radius));
            for (EntityLivingBase target : nearby) {
                if (!target.isEntityAlive() || target == entity) continue;
                Vec3d diff = new Vec3d(target.posX - center.x, (target.posY + target.height * 0.5) - center.y, target.posZ - center.z);
                double dist = Math.max(diff.length(), 0.2);
                if (dist <= radius) {
                    double strength = (1.0 - dist / radius) * 1.2;
                    Vec3d dir = diff.normalize();
                    target.motionX += dir.x * strength;
                    target.motionY += Math.max(0.5, dir.y * strength + 0.4);
                    target.motionZ += dir.z * strength;
                    target.velocityChanged = true;
                }
            }
            world.playSound(null, entity.getPosition(), ModSounds.WIND_CHARGE_BURST, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            if (world instanceof WorldServer) {
                ((WorldServer) world).spawnParticle(EnumParticleTypes.CLOUD, center.x, center.y, center.z, 14, 0.7, 0.5, 0.7, 0.15);
            }
        }

        if (entity.isPotionActive(ModEffects.WEAVING)) {
            if (entity instanceof EntityPlayer || world.getGameRules().getBoolean("mobGriefing")) {
                int count = 2 + world.rand.nextInt(2);
                BlockPos base = entity.getPosition();
                int placed = 0;
                for (int tries = 0; tries < 12 && placed < count; tries++) {
                    BlockPos p = base.add(world.rand.nextInt(3) - 1, world.rand.nextInt(2), world.rand.nextInt(3) - 1);
                    if (world.isAirBlock(p)) {
                        world.setBlockState(p, Blocks.WEB.getDefaultState(), 3);
                        placed++;
                    }
                }
            }
        }

        if (entity.isPotionActive(ModEffects.OOZING) && !(entity instanceof EntitySlime)) {
            for (int i = 0; i < 2; i++) {
                EntitySlime slime = new EntitySlime(world);
                slime.setPosition(entity.posX + (world.rand.nextDouble() - 0.5) * 0.6,
                        entity.posY + 0.2,
                        entity.posZ + (world.rand.nextDouble() - 0.5) * 0.6);
                world.spawnEntity(slime);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        World world = entity.world;
        if (world.isRemote) return;

        if (entity.isPotionActive(ModEffects.INFESTED) && !(entity instanceof EntitySilverfish) && world.rand.nextFloat() < 0.10F) {
            int count = 1 + world.rand.nextInt(2);
            for (int i = 0; i < count; i++) {
                EntitySilverfish sf = new EntitySilverfish(world);
                sf.setPosition(entity.posX, entity.posY + 0.5, entity.posZ);
                sf.motionX = (world.rand.nextDouble() - 0.5) * 0.4;
                sf.motionY = 0.25;
                sf.motionZ = (world.rand.nextDouble() - 0.5) * 0.4;
                world.spawnEntity(sf);
            }
        }
    }
}
