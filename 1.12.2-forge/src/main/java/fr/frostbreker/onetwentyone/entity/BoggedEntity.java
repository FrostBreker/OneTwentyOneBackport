package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.loot.Loot;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackRangedBow;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.util.Collections;
import java.util.List;

/** The bogged of 1.21: a skeleton of the swamps with less health, slower poisoned arrows and mushrooms to shear. */
public class BoggedEntity extends AbstractSkeleton implements IShearable {
    private static final DataParameter<Boolean> SHEARED = EntityDataManager.createKey(BoggedEntity.class, DataSerializers.BOOLEAN);
    private static final ResourceLocation SHEARING_LOOT = OneTwentyOneMod.id("shearing/bogged");

    public BoggedEntity(World level) {
        super(level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute().add(SharedMonsterAttributes.MAX_HEALTH, 16.0D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(SHEARED, false);
    }

    public boolean isSheared() {
        return this.dataManager.get(SHEARED);
    }

    public void setSheared(boolean sheared) {
        this.dataManager.set(SHEARED, sheared);
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess level, BlockPos pos) {
        return !this.isSheared() && this.isEntityAlive();
    }

    
    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess access, BlockPos pos, int fortune) {
        this.world.playSound(null, this.posX, this.posY, this.posZ, ModSounds.BOGGED_SHEAR.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
        GameEvent.post(this, GameEvent.SHEAR);
        this.setSheared(true);
        Loot.Context context = new Loot.Context(this.rand);
        context.entity = this;
        return this.world.isRemote ? Collections.emptyList() : Loot.roll(SHEARING_LOOT, context);
    }

    @Override
    protected EntityArrow getArrow(float distanceFactor) {
        EntityArrow arrow = super.getArrow(distanceFactor);
        if (arrow instanceof EntityTippedArrow tipped) {
            tipped.addEffect(new PotionEffect(MobEffects.POISON, 100));
        }
        return arrow;
    }

    /** The bogged waits 70 ticks between two arrows, and 50 in hard. */
    @Override
    public void setCombatTask() {
        super.setCombatTask();
        if (this.world != null && !this.world.isRemote) {
            EntityAIAttackRangedBow<AbstractSkeleton> bow = ReflectionHelper.getPrivateValue(AbstractSkeleton.class, this, "aiArrowAttack", "field_85037_d");
            if (bow != null) {
                bow.setAttackCooldown(this.world.getDifficulty() == EnumDifficulty.HARD ? 50 : 70);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("sheared", this.isSheared());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setSheared(tag.getBoolean("sheared"));
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.BOGGED_STEP.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BOGGED_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BOGGED_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BOGGED_DEATH.get();
    }

    @Override
    protected ResourceLocation getLootTable() {
        return OneTwentyOneMod.id("entities/bogged");
    }
}
