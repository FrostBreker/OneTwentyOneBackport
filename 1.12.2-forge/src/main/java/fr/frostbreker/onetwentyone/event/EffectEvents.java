package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.util.Later;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.PotionColorCalculationEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** What the effects of 1.21 do: wind, cobwebs and slimes at a death, silverfish at a blow, and their own particles. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class EffectEvents {
    private EffectEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity.world instanceof WorldServer level)) {
            return;
        }
        if (entity.isPotionActive(ModEffects.WIND_CHARGED.get())) {
            WindBurst.explode(level, entity, new Vec3d(entity.posX, C.getY(entity, 0.5D), entity.posZ), 3.0F + entity.getRNG().nextFloat() * 2.0F,
                    1.0F, ModSounds.BREEZE_WIND_BURST.get());
        }
        if (entity.isPotionActive(ModEffects.WEAVING.get()) && (entity instanceof EntityPlayer || level.getGameRules().getBoolean("mobGriefing"))) {
            weave(level, entity.getRNG(), Later.onPos(entity));
        }
        if (entity.isPotionActive(ModEffects.OOZING.get())) {
            ooze(level, entity);
        }
    }

    private static void weave(WorldServer level, Random random, BlockPos center) {
        Set<BlockPos> places = new HashSet<>();
        int wanted = MathHelper.getInt(random, 2, 3);
        for (int tries = 0; tries < 15; tries++) {
            BlockPos pos = center.add(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            if (level.getBlockState(pos).getMaterial().isReplaceable() && C.isFaceSturdy(level.getBlockState(pos.down()), level, pos.down(), EnumFacing.UP)) {
                places.add(pos.toImmutable());
                if (places.size() >= wanted) {
                    break;
                }
            }
        }
        for (BlockPos pos : places) {
            level.setBlockState(pos, Blocks.WEB.getDefaultState(), 3);
            level.playSound(null, pos, ModSounds.COBWEB_PLACE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            C.sendParticles(level, ParticleTypes.POOF, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 10, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }

    /** The size of a slime is private here, but every slime reads it from its file. */
    static void setSize(EntitySlime slime, int size) {
        NBTTagCompound tag = new NBTTagCompound();
        slime.writeEntityToNBT(tag);
        tag.setInteger("Size", size - 1);
        slime.readEntityFromNBT(tag);
        slime.setHealth(slime.getMaxHealth());
    }

    private static void ooze(WorldServer level, EntityLivingBase entity) {
        int cramming = level.getGameRules().getInt("maxEntityCramming");
        int count = 2;
        if (cramming >= 1) {
            count = MathHelper.clamp(cramming - level.getEntitiesWithinAABB(EntitySlime.class, entity.getEntityBoundingBox().grow(2.0D), slime -> slime != entity).size(), 0, 2);
        }
        for (int i = 0; i < count; i++) {
            EntitySlime slime = new EntitySlime(level);
            if (slime != null) {
                setSize(slime, 2);
                slime.setLocationAndAngles(entity.posX, entity.posY + 0.5D, entity.posZ, level.rand.nextFloat() * 360.0F, 0.0F);
                level.spawnEntity(slime);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity.world instanceof WorldServer level) || event.getAmount() <= 0.0F || !entity.isPotionActive(ModEffects.INFESTED.get())) {
            return;
        }
        Random random = entity.getRNG();
        if (random.nextFloat() > 0.1F) {
            return;
        }
        for (int i = MathHelper.getInt(random, 1, 2); i > 0; i--) {
            EntitySilverfish silverfish = new EntitySilverfish(level);
            if (silverfish != null) {
                Vec3d look = C.multiply(entity.getLookVec().scale(0.3D), 1.0D, 1.5D, 1.0D)
                        .rotateYaw(MathHelper.nextFloat(random, (float) -Math.PI / 2.0F, (float) Math.PI / 2.0F));
                silverfish.setLocationAndAngles(entity.posX, C.getY(entity, 0.5D), entity.posZ, level.rand.nextFloat() * 360.0F, 0.0F);
                C.setDeltaMovement(silverfish, look);
                level.spawnEntity(silverfish);
                silverfish.playSound(SoundEvents.ENTITY_SILVERFISH_HURT, 1.0F, 1.0F);
            }
        }
    }

    @SubscribeEvent
    public static void onApplicable(PotionEvent.PotionApplicableEvent event) {
        Potion effect = event.getPotionEffect().getPotion();
        if (effect == ModEffects.INFESTED.get() && C.is(event.getEntity(), ModTags.IMMUNE_TO_INFESTED) || effect == ModEffects.OOZING.get() && C.is(event.getEntity(), ModTags.IMMUNE_TO_OOZING)) {
            event.setResult(Event.Result.DENY);
        }
    }

    /** The omens are heard when they come. */
    @SubscribeEvent
    public static void onAdded(PotionEvent.PotionAddedEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity.world.isRemote || event.getOldPotionEffect() != null) {
            return;
        }
        Potion effect = event.getPotionEffect().getPotion();
        SoundEvent sound = effect == ModEffects.BAD_OMEN.get() ? ModSounds.MOB_EFFECT_BAD_OMEN.get()
                : effect == ModEffects.TRIAL_OMEN.get() ? ModSounds.MOB_EFFECT_TRIAL_OMEN.get()
                : effect == ModEffects.RAID_OMEN.get() ? ModSounds.MOB_EFFECT_RAID_OMEN.get() : null;
        if (sound != null) {
            entity.world.playSound(null, entity.posX, entity.posY, entity.posZ, sound, entity.getSoundCategory(), 1.0F, 1.0F);
        }
    }


    // --- particles ----------------------------------------------------------------------------------------------

    @Nullable
    private static ParticleType particle(Potion effect) {
        if (effect == ModEffects.WIND_CHARGED.get()) {
            return ModParticles.SMALL_GUST.get();
        }
        if (effect == ModEffects.WEAVING.get()) {
            return ModParticles.ITEM_COBWEB.get();
        }
        if (effect == ModEffects.OOZING.get()) {
            return ParticleTypes.ITEM_SLIME;
        }
        if (effect == ModEffects.INFESTED.get()) {
            return ModParticles.INFESTED.get();
        }
        if (effect == ModEffects.TRIAL_OMEN.get()) {
            return ModParticles.TRIAL_OMEN.get();
        }
        return effect == ModEffects.RAID_OMEN.get() ? ModParticles.RAID_OMEN.get() : null;
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity.world instanceof WorldServer level) || entity.getActivePotionMap().isEmpty()) {
            return;
        }
        List<ParticleType> particles = new ArrayList<>();
        boolean ambient = true;
        for (PotionEffect instance : entity.getActivePotionEffects()) {
            ParticleType particle = instance.doesShowParticles() ? particle(instance.getPotion()) : null;
            if (particle != null) {
                particles.add(particle);
                ambient &= instance.getIsAmbient();
            }
        }
        if (!particles.isEmpty() && entity.getRNG().nextInt((entity.isInvisible() ? 15 : 4) * (ambient ? 5 : 1)) == 0) {
            C.sendParticles(level, particles.get(entity.getRNG().nextInt(particles.size())),
                    entity.posX + entity.width * (entity.getRNG().nextDouble() - 0.5D), entity.posY + entity.height * entity.getRNG().nextDouble(),
                    entity.posZ + entity.width * (entity.getRNG().nextDouble() - 0.5D), 0, 1.0D, 1.0D, 1.0D, 1.0D);
        }
    }

    /** These effects have particles of their own instead of the coloured spirals. */
    @SubscribeEvent
    public static void onColor(PotionColorCalculationEvent event) {
        boolean own = false;
        for (PotionEffect instance : event.getEffects()) {
            if (instance.doesShowParticles()) {
                if (particle(instance.getPotion()) == null) {
                    return;
                }
                own = true;
            }
        }
        if (own) {
            event.shouldHideParticles(true);
        }
    }
}
