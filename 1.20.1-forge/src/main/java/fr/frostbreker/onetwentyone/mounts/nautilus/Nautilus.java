package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.mojang.serialization.Dynamic;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

/** Lives in the oceans, dries on land, hunts pufferfish and can be tamed with them. */
public class Nautilus extends AbstractNautilus {
    private static final int AIR = 300;

    public Nautilus(EntityType<? extends Nautilus> type, Level level) {
        super(type, level);
    }

    @Override
    protected Brain.Provider<Nautilus> brainProvider() {
        return NautilusMind.provider();
    }

    @Override
    protected Brain<?> makeBrain(Dynamic<?> data) {
        return NautilusMind.make(this.brainProvider().makeBrain(data), true);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<Nautilus> getBrain() {
        return (Brain<Nautilus>) super.getBrain();
    }

    @Override
    protected void customServerAiStep() {
        this.getBrain().tick((ServerLevel) this.level(), this);
        NautilusMind.chooseActivity(this.getBrain());
        super.customServerAiStep();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        Nautilus baby = MountsOfMayhem.NAUTILUS.get().create(level);
        if (baby != null && this.isTame()) {
            baby.setOwnerUUID(this.getOwnerUUID());
            baby.setTame(true);
        }
        return baby;
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public int getMaxAirSupply() {
        return AIR;
    }

    @Override
    public void baseTick() {
        int air = this.getAirSupply();
        super.baseTick();
        if (!this.isNoAi() && !this.level().isClientSide) {
            if (this.isAlive() && !this.isInWater()) {
                this.setAirSupply(air - 1);
                if (this.getAirSupply() <= -20) {
                    this.setAirSupply(0);
                    this.hurt(this.damageSources().dryOut(), 2.0F);
                }
            } else {
                this.setAirSupply(AIR);
            }
        }
    }

    private SoundEvent choose(RegistryObject<SoundEvent> water, RegistryObject<SoundEvent> land, RegistryObject<SoundEvent> babyWater, RegistryObject<SoundEvent> babyLand) {
        return (this.isUnderWater() ? this.isBaby() ? babyWater : water : this.isBaby() ? babyLand : land).get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.choose(ModSounds.NAUTILUS_AMBIENT, ModSounds.NAUTILUS_AMBIENT_LAND, ModSounds.BABY_NAUTILUS_AMBIENT, ModSounds.BABY_NAUTILUS_AMBIENT_LAND);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.choose(ModSounds.NAUTILUS_HURT, ModSounds.NAUTILUS_HURT_LAND, ModSounds.BABY_NAUTILUS_HURT, ModSounds.BABY_NAUTILUS_HURT_LAND);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.choose(ModSounds.NAUTILUS_DEATH, ModSounds.NAUTILUS_DEATH_LAND, ModSounds.BABY_NAUTILUS_DEATH, ModSounds.BABY_NAUTILUS_DEATH_LAND);
    }

    @Override
    protected SoundEvent getDashSound() {
        return (this.isUnderWater() ? ModSounds.NAUTILUS_DASH : ModSounds.NAUTILUS_DASH_LAND).get();
    }

    @Override
    protected SoundEvent getDashReadySound() {
        return (this.isUnderWater() ? ModSounds.NAUTILUS_DASH_READY : ModSounds.NAUTILUS_DASH_READY_LAND).get();
    }

    @Override
    protected SoundEvent getMealSound() {
        return (this.isBaby() ? ModSounds.BABY_NAUTILUS_EAT : ModSounds.NAUTILUS_EAT).get();
    }

    @Override
    protected SoundEvent getSwimSound() {
        return (this.isBaby() ? ModSounds.BABY_NAUTILUS_SWIM : ModSounds.NAUTILUS_SWIM).get();
    }
}
