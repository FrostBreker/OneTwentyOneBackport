package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.item.OminousBottleItem;
import fr.frostbreker.onetwentyone.mixin.SlimeInvoker;
import fr.frostbreker.onetwentyone.omen.RaidOmen;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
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
        if (!(entity.level instanceof ServerLevel level)) {
            return;
        }
        if (entity.hasEffect(ModEffects.WIND_CHARGED.get())) {
            WindBurst.explode(level, entity, new Vec3(entity.getX(), entity.getY(0.5D), entity.getZ()), 3.0F + entity.getRandom().nextFloat() * 2.0F,
                    1.0F, ModSounds.BREEZE_WIND_BURST.get());
        }
        if (entity.hasEffect(ModEffects.WEAVING.get()) && (entity instanceof Player || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) {
            weave(level, entity.getRandom(), entity.getOnPos());
        }
        if (entity.hasEffect(ModEffects.OOZING.get())) {
            ooze(level, entity);
        }
    }

    private static void weave(ServerLevel level, Random random, BlockPos center) {
        Set<BlockPos> places = new HashSet<>();
        int wanted = Mth.randomBetweenInclusive(random, 2, 3);
        for (BlockPos pos : BlockPos.randomInCube(random, 15, center, 1)) {
            if (level.getBlockState(pos).getMaterial().isReplaceable() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                places.add(pos.immutable());
                if (places.size() >= wanted) {
                    break;
                }
            }
        }
        for (BlockPos pos : places) {
            level.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 3);
            level.playSound(null, pos, ModSounds.COBWEB_PLACE.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 10, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }

    private static void ooze(ServerLevel level, LivingEntity entity) {
        int cramming = level.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
        int count = 2;
        if (cramming >= 1) {
            count = Mth.clamp(cramming - level.getEntitiesOfClass(Slime.class, entity.getBoundingBox().inflate(2.0D), slime -> slime != entity).size(), 0, 2);
        }
        for (int i = 0; i < count; i++) {
            Slime slime = EntityType.SLIME.create(level);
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
        if (!(entity.level instanceof ServerLevel level) || event.getAmount() <= 0.0F || !entity.hasEffect(ModEffects.INFESTED.get())) {
            return;
        }
        Random random = entity.getRandom();
        if (random.nextFloat() > 0.1F) {
            return;
        }
        for (int i = Mth.randomBetweenInclusive(random, 1, 2); i > 0; i--) {
            Silverfish silverfish = EntityType.SILVERFISH.create(level);
            if (silverfish != null) {
                Vec3 look = entity.getLookAngle().scale(0.3D).multiply(1.0D, 1.5D, 1.0D)
                        .yRot(Mth.randomBetween(random, (float) -Math.PI / 2.0F, (float) Math.PI / 2.0F));
                silverfish.moveTo(entity.getX(), entity.getY(0.5D), entity.getZ(), level.random.nextFloat() * 360.0F, 0.0F);
                silverfish.setDeltaMovement(look);
                level.addFreshEntity(silverfish);
                silverfish.playSound(SoundEvents.SILVERFISH_HURT, 1.0F, 1.0F);
            }
        }
    }

    @SubscribeEvent
    public static void onApplicable(PotionEvent.PotionApplicableEvent event) {
        MobEffect effect = event.getPotionEffect().getEffect();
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
        MobEffect effect = event.getPotionEffect().getEffect();
        SoundEvent sound = effect == MobEffects.BAD_OMEN ? ModSounds.MOB_EFFECT_BAD_OMEN.get()
                : effect == ModEffects.TRIAL_OMEN.get() ? ModSounds.MOB_EFFECT_TRIAL_OMEN.get()
                : effect == ModEffects.RAID_OMEN.get() ? ModSounds.MOB_EFFECT_RAID_OMEN.get() : null;
        if (sound != null) {
            entity.level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, entity.getSoundSource(), 1.0F, 1.0F);
        }
    }

    /** A captain who dies outside a raid leaves an ominous bottle. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Pillager pillager && !pillager.hasActiveRaid()
                && ItemStack.matches(pillager.getItemBySlot(EquipmentSlot.HEAD), Raid.getLeaderBannerInstance())
                && pillager.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            event.getDrops().add(new ItemEntity(pillager.level, pillager.getX(), pillager.getY(), pillager.getZ(),
                    OminousBottleItem.withAmplifier(pillager.getRandom().nextInt(5))));
        }
    }

    // --- particles ----------------------------------------------------------------------------------------------

    @Nullable
    private static ParticleOptions particle(MobEffect effect) {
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
        if (!(entity.level instanceof ServerLevel level) || entity.getActiveEffectsMap().isEmpty()) {
            return;
        }
        List<ParticleOptions> particles = new ArrayList<>();
        boolean ambient = true;
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            ParticleOptions particle = instance.isVisible() ? particle(instance.getEffect()) : null;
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
        for (MobEffectInstance instance : event.getEffects()) {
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
