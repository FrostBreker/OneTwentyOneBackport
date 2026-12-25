package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** The mount of some drowned. It burns in the sun without armor, and wears corals in the warm oceans. */
public class ZombieNautilus extends AbstractNautilus {
    private static final DataParameter<Boolean> WARM = EntityDataManager.createKey(ZombieNautilus.class, DataSerializers.BOOLEAN);

    public ZombieNautilus(World level) {
        super(level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return AbstractNautilus.createAttributes().add(SharedMonsterAttributes.MOVEMENT_SPEED, 1.1D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(WARM, false);
    }

    public boolean isWarm() {
        return this.dataManager.get(WARM);
    }

    public void setWarm(boolean warm) {
        this.dataManager.set(WARM, warm);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("variant", this.isWarm() ? "warm" : "temperate");
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setWarm(tag.getString("variant").endsWith("warm"));
    }

    @Override
    public @Nullable IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        this.setWarm(isWarmPlace(this.world, new BlockPos(this)));
        return super.onInitialSpawn(difficulty, data);
    }

    /** It counts as a monster among those that the world lets in, although it is an animal. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return !(forSpawnCount && this.isNoDespawnRequired()) && type == EnumCreatureType.MONSTER;
    }

    @Override
    protected void initEntityAI() {
        NautilusMind.learn(this, false);
    }

    @Override
    public boolean getCanSpawnHere() {
        return super.getCanSpawnHere() && this.world.getDifficulty() != EnumDifficulty.PEACEFUL && this.world.getLightFromNeighbors(new BlockPos(this)) <= this.rand.nextInt(8);
    }

    /** Dead nautiluses do not breathe. */
    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    /** This version has no warm oceans of its own: the sea near a hot coast is one. */
    private static boolean isWarmPlace(World level, BlockPos pos) {
        if (Later.biomeAt(level, pos).getPath().contains("warm_ocean")) {
            return true;
        }
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            for (int distance = 32; distance <= 96; distance += 32) {
                BlockPos place = pos.offset(side, distance);
                if (level.isBlockLoaded(place) && level.getBiome(place).getDefaultTemperature() > 0.9F) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void onLivingUpdate() {
        if (!this.world.isRemote && this.isEntityAlive() && MountsOfMayhem.isInSun(this) && this.getArmor().isEmpty()) {
            this.setFire(8);
        }
        super.onLivingUpdate();
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        return null;
    }

    @Override
    public boolean isChild() {
        return false;
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return super.canBeLeashedTo(player) && !(Later.firstPassenger(this) instanceof EntityLiving);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return (C.isUnderWater(this) ? ModSounds.ZOMBIE_NAUTILUS_AMBIENT : ModSounds.ZOMBIE_NAUTILUS_AMBIENT_LAND).get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return (C.isUnderWater(this) ? ModSounds.ZOMBIE_NAUTILUS_HURT : ModSounds.ZOMBIE_NAUTILUS_HURT_LAND).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return (C.isUnderWater(this) ? ModSounds.ZOMBIE_NAUTILUS_DEATH : ModSounds.ZOMBIE_NAUTILUS_DEATH_LAND).get();
    }

    @Override
    protected SoundEvent getDashSound() {
        return (C.isUnderWater(this) ? ModSounds.ZOMBIE_NAUTILUS_DASH : ModSounds.ZOMBIE_NAUTILUS_DASH_LAND).get();
    }

    @Override
    protected SoundEvent getDashReadySound() {
        return (C.isUnderWater(this) ? ModSounds.ZOMBIE_NAUTILUS_DASH_READY : ModSounds.ZOMBIE_NAUTILUS_DASH_READY_LAND).get();
    }

    @Override
    protected SoundEvent getMealSound() {
        return ModSounds.ZOMBIE_NAUTILUS_EAT.get();
    }

    @Override
    protected SoundEvent getSwimSound() {
        return ModSounds.ZOMBIE_NAUTILUS_SWIM.get();
    }

    @Override
    protected ResourceLocation getLootTable() {
        return OneTwentyOneMod.id("entities/zombie_nautilus");
    }
}
