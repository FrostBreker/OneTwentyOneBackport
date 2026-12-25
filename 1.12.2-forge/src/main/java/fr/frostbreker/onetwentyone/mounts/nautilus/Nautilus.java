package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Lives in the oceans, dries on land, hunts pufferfish and can be tamed with them. */
public class Nautilus extends AbstractNautilus {
    private static final int AIR = 300;

    public Nautilus(World level) {
        super(level);
    }

    /** It counts as a creature of the water among those that the world lets in, although it is an animal. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return !(forSpawnCount && this.isNoDespawnRequired()) && type == EnumCreatureType.WATER_CREATURE;
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        Nautilus baby = new Nautilus(this.world);
        if (this.isTamed()) {
            baby.setOwnerId(this.getOwnerId());
            baby.setTamed(true);
        }
        return baby;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEFINED;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void onEntityUpdate() {
        int air = this.getAir();
        super.onEntityUpdate();
        if (!this.isAIDisabled() && !this.world.isRemote) {
            if (this.isEntityAlive() && !this.isInWater()) {
                this.setAir(air - 1);
                if (this.getAir() <= -20) {
                    this.setAir(0);
                    this.attackEntityFrom(DamageSource.DROWN, 2.0F);
                }
            } else {
                this.setAir(AIR);
            }
        }
    }

    private SoundEvent choose(RegistryObject<SoundEvent> water, RegistryObject<SoundEvent> land, RegistryObject<SoundEvent> babyWater, RegistryObject<SoundEvent> babyLand) {
        return (C.isUnderWater(this) ? this.isChild() ? babyWater : water : this.isChild() ? babyLand : land).get();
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
        return (C.isUnderWater(this) ? ModSounds.NAUTILUS_DASH : ModSounds.NAUTILUS_DASH_LAND).get();
    }

    @Override
    protected SoundEvent getDashReadySound() {
        return (C.isUnderWater(this) ? ModSounds.NAUTILUS_DASH_READY : ModSounds.NAUTILUS_DASH_READY_LAND).get();
    }

    @Override
    protected SoundEvent getMealSound() {
        return (this.isChild() ? ModSounds.BABY_NAUTILUS_EAT : ModSounds.NAUTILUS_EAT).get();
    }

    @Override
    protected SoundEvent getSwimSound() {
        return (this.isChild() ? ModSounds.BABY_NAUTILUS_SWIM : ModSounds.NAUTILUS_SWIM).get();
    }

    @Override
    protected ResourceLocation getLootTable() {
        return OneTwentyOneMod.id("entities/nautilus");
    }
}
