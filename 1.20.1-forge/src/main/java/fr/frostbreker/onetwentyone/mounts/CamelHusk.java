package fr.frostbreker.onetwentyone.mounts;

import com.mojang.serialization.Dynamic;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.CamelAiInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The mount of a husk and a parched. It has no young, and only eats rabbit feet. */
public class CamelHusk extends Camel {
    public CamelHusk(EntityType<? extends Camel> type, Level level) {
        super(type, level);
    }

    @Override
    protected Brain.Provider<Camel> brainProvider() {
        return Brain.provider(List.of(MemoryModuleType.IS_PANICKING, MemoryModuleType.HURT_BY, MemoryModuleType.HURT_BY_ENTITY, MemoryModuleType.WALK_TARGET, MemoryModuleType.LOOK_TARGET,
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.TEMPTING_PLAYER,
                MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryModuleType.GAZE_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED, MemoryModuleType.BREED_TARGET,
                MemoryModuleType.NEAREST_VISIBLE_ADULT),
                List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, MountsOfMayhem.CAMEL_HUSK_TEMPTATIONS.get(), SensorType.NEAREST_ADULT));
    }

    @Override
    protected Brain<?> makeBrain(Dynamic<?> data) {
        return CamelAiInvoker.invokeMakeBrain(this.brainProvider().makeBrain(data));
    }

    private boolean isMobControlled() {
        return this.getFirstPassenger() instanceof Mob;
    }

    /** A husk needs no saddle. */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Mob rider ? rider : super.getControllingPassenger();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        this.setPersistenceRequired();
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return super.canBeLeashed(player) && !this.isMobControlled();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(MountsOfMayhem.CAMEL_HUSK_FOOD);
    }

    @Override
    public boolean canMate(Animal other) {
        return false;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Nullable
    @Override
    public Camel getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CAMEL_HUSK_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CAMEL_HUSK_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CAMEL_HUSK_HURT.get();
    }

    @Override
    protected SoundEvent getEatingSound() {
        return ModSounds.CAMEL_HUSK_EAT.get();
    }

    @Override
    public SoundEvent getSaddleSoundEvent() {
        return ModSounds.CAMEL_HUSK_SADDLE.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        super.playSound((state.is(BlockTags.SAND) ? ModSounds.CAMEL_HUSK_STEP_SAND : ModSounds.CAMEL_HUSK_STEP).get(), 0.4F, 1.0F);
    }

    /** The camel names these sounds itself when it plays them. */
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        SoundEvent own = sound == SoundEvents.CAMEL_DASH ? ModSounds.CAMEL_HUSK_DASH.get() : sound == SoundEvents.CAMEL_SIT ? ModSounds.CAMEL_HUSK_SIT.get()
                : sound == SoundEvents.CAMEL_STAND ? ModSounds.CAMEL_HUSK_STAND.get() : sound;
        super.playSound(own, volume, pitch);
    }
}
