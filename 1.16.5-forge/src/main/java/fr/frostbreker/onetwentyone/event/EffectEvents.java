package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.item.OminousBottleItem;
import fr.frostbreker.onetwentyone.mixin.SlimeInvoker;
import fr.frostbreker.onetwentyone.omen.RaidOmen;
import fr.frostbreker.onetwentyone.util.Later;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.monster.PillagerEntity;
import net.minecraft.entity.monster.SilverfishEntity;
import net.minecraft.entity.monster.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.raid.Raid;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.PotionColorCalculationEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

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
        LivingEntity entity = event.getEntityLiving();
        if (!(entity.level instanceof ServerWorld level)) {
            return;
        }
        if (entity.hasEffect(ModEffects.WIND_CHARGED.get())) {
            WindBurst.explode(level, entity, new Vector3d(entity.getX(), entity.getY(0.5D), entity.getZ()), 3.0F + entity.getRandom().nextFloat() * 2.0F,
                    1.0F, ModSounds.BREEZE_WIND_BURST.get());
        }
        if (entity.hasEffect(ModEffects.WEAVING.get()) && (entity instanceof PlayerEntity || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) {
            weave(level, entity.getRandom(), Later.onPos(entity));
        }
        if (entity.hasEffect(ModEffects.OOZING.get())) {
            ooze(level, entity);
        }
    }

    private static void weave(ServerWorld level, Random random, BlockPos center) {
        Set<BlockPos> places = new HashSet<>();
        int wanted = MathHelper.nextInt(random, 2, 3);
        for (int tries = 0; tries < 15; tries++) {
            BlockPos pos = center.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            if (level.getBlockState(pos).getMaterial().isReplaceable() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                places.add(pos.immutable());
                if (places.size() >= wanted) {
                    break;
                }
            }
        }
        for (BlockPos pos : places) {
            level.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 3);
            level.playSound(null, pos, ModSounds.COBWEB_PLACE.get(), net.minecraft.util.SoundCategory.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 10, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }

    private static void ooze(ServerWorld level, LivingEntity entity) {
        int cramming = level.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
        int count = 2;
        if (cramming >= 1) {
            count = MathHelper.clamp(cramming - level.getEntitiesOfClass(SlimeEntity.class, entity.getBoundingBox().inflate(2.0D), slime -> slime != entity).size(), 0, 2);
        }
        for (int i = 0; i < count; i++) {
            SlimeEntity slime = EntityType.SLIME.create(level);
            if (slime != null) {
                ((SlimeInvoker) slime).callSetSize(2, true);
                slime.moveTo(entity.getX(), entity.getY() + 0.5D, entity.getZ(), level.random.nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(slime);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (!(entity.level instanceof ServerWorld level) || event.getAmount() <= 0.0F || !entity.hasEffect(ModEffects.INFESTED.get())) {
            return;
        }
        Random random = entity.getRandom();
        if (random.nextFloat() > 0.1F) {
            return;
        }
        for (int i = MathHelper.nextInt(random, 1, 2); i > 0; i--) {
            SilverfishEntity silverfish = EntityType.SILVERFISH.create(level);
            if (silverfish != null) {
                Vector3d look = entity.getLookAngle().scale(0.3D).multiply(1.0D, 1.5D, 1.0D)
                        .yRot(MathHelper.nextFloat(random, (float) -Math.PI / 2.0F, (float) Math.PI / 2.0F));
                silverfish.moveTo(entity.getX(), entity.getY(0.5D), entity.getZ(), level.random.nextFloat() * 360.0F, 0.0F);
                silverfish.setDeltaMovement(look);
                level.addFreshEntity(silverfish);
                silverfish.playSound(SoundEvents.SILVERFISH_HURT, 1.0F, 1.0F);
            }
        }
    }

    @SubscribeEvent
    public static void onApplicable(PotionEvent.PotionApplicableEvent event) {
        Effect effect = event.getPotionEffect().getEffect();
        EntityType<?> type = event.getEntity().getType();
        if (effect == ModEffects.INFESTED.get() && type.is(ModTags.IMMUNE_TO_INFESTED) || effect == ModEffects.OOZING.get() && type.is(ModTags.IMMUNE_TO_OOZING)) {
            event.setResult(Event.Result.DENY);
        }
    }

    /** The omens are heard when they come. */
    @SubscribeEvent
    public static void onAdded(PotionEvent.PotionAddedEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity.level.isClientSide || event.getOldPotionEffect() != null || RaidOmen.raidPlace() != null) {
            return;
        }
        Effect effect = event.getPotionEffect().getEffect();
        SoundEvent sound = effect == Effects.BAD_OMEN ? ModSounds.MOB_EFFECT_BAD_OMEN.get()
                : effect == ModEffects.TRIAL_OMEN.get() ? ModSounds.MOB_EFFECT_TRIAL_OMEN.get()
                : effect == ModEffects.RAID_OMEN.get() ? ModSounds.MOB_EFFECT_RAID_OMEN.get() : null;
        if (sound != null) {
            entity.level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, entity.getSoundSource(), 1.0F, 1.0F);
        }
    }

    /** A captain who dies outside a raid leaves an ominous bottle. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof PillagerEntity pillager && !pillager.hasActiveRaid()
                && ItemStack.matches(pillager.getItemBySlot(EquipmentSlotType.HEAD), Raid.getLeaderBannerInstance())
                && pillager.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            event.getDrops().add(new ItemEntity(pillager.level, pillager.getX(), pillager.getY(), pillager.getZ(),
                    OminousBottleItem.withAmplifier(pillager.getRandom().nextInt(5))));
        }
    }

    // --- particles ----------------------------------------------------------------------------------------------

    @Nullable
    private static IParticleData particle(Effect effect) {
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
        LivingEntity entity = event.getEntityLiving();
        if (!(entity.level instanceof ServerWorld level) || entity.getActiveEffectsMap().isEmpty()) {
            return;
        }
        List<IParticleData> particles = new ArrayList<>();
        boolean ambient = true;
        for (EffectInstance instance : entity.getActiveEffects()) {
            IParticleData particle = instance.isVisible() ? particle(instance.getEffect()) : null;
            if (particle != null) {
                particles.add(particle);
                ambient &= instance.isAmbient();
            }
        }
        if (!particles.isEmpty() && entity.getRandom().nextInt((entity.isInvisible() ? 15 : 4) * (ambient ? 5 : 1)) == 0) {
            level.sendParticles(particles.get(entity.getRandom().nextInt(particles.size())),
                    entity.getRandomX(0.5D), entity.getRandomY(), entity.getRandomZ(0.5D), 0, 1.0D, 1.0D, 1.0D, 1.0D);
        }
    }

    /** These effects have particles of their own instead of the coloured spirals. */
    @SubscribeEvent
    public static void onColor(PotionColorCalculationEvent event) {
        boolean own = false;
        for (EffectInstance instance : event.getEffects()) {
            if (instance.isVisible()) {
                if (particle(instance.getEffect()) == null) {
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
