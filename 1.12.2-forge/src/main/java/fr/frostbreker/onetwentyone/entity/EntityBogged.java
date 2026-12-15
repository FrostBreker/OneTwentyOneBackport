package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

public class EntityBogged extends EntitySkeleton {
    private static final DataParameter<Boolean> SHEARED = EntityDataManager.createKey(EntityBogged.class, DataSerializers.BOOLEAN);

    public EntityBogged(World worldIn) { super(worldIn); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(16.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(SHEARED, false);
    }

    public boolean isSheared() { return this.dataManager.get(SHEARED); }
    public void setSheared(boolean s) { this.dataManager.set(SHEARED, s); }

    @Override
    protected boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() == Items.SHEARS && !isSheared()) {
            if (!world.isRemote) {
                setSheared(true);
                playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1.0F, 1.0F);
                dropItem(Item.getItemFromBlock(Blocks.RED_MUSHROOM), 1);
                dropItem(Item.getItemFromBlock(Blocks.BROWN_MUSHROOM), 1);
                stack.damageItem(1, player);
            }
            return true;
        }
        return super.processInteract(player, hand);
    }

    @Override
    protected EntityArrow getArrow(float distanceFactor) {
        EntityArrow arrow = super.getArrow(distanceFactor);
        if (arrow instanceof EntityTippedArrow) {
            ((EntityTippedArrow) arrow).addEffect(new PotionEffect(MobEffects.POISON, 100, 0));
        }
        return arrow;
    }

    /** Vanilla drops: arrows, bones and a Poison tipped arrow (player kill). */
    @Override
    @javax.annotation.Nullable
    protected net.minecraft.util.ResourceLocation getLootTable() {
        return new net.minecraft.util.ResourceLocation(fr.frostbreker.onetwentyone.OneTwentyOneMod.MOD_ID, "entities/bogged");
    }

    @Override public void writeEntityToNBT(NBTTagCompound tag) { super.writeEntityToNBT(tag); tag.setBoolean("sheared", isSheared()); }
    @Override public void readEntityFromNBT(NBTTagCompound tag) { super.readEntityFromNBT(tag); setSheared(tag.getBoolean("sheared")); }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.BOGGED_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.BOGGED_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.BOGGED_DEATH; }
    @Override protected SoundEvent getStepSound() { return ModSounds.BOGGED_STEP; }

    /** Vanilla 1.21: the bogged shoots slower than a skeleton (50 ticks on hard, 70 otherwise). */
    @Override
    public void setCombatTask() {
        super.setCombatTask();
        if (this.world == null || this.world.isRemote) return;
        try {
            for (java.lang.reflect.Field f : net.minecraft.entity.monster.AbstractSkeleton.class.getDeclaredFields()) {
                if (net.minecraft.entity.ai.EntityAIAttackRangedBow.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object g = f.get(this);
                    if (g != null) {
                        ((net.minecraft.entity.ai.EntityAIAttackRangedBow<?>) g).setAttackCooldown(
                                this.world.getDifficulty() == net.minecraft.world.EnumDifficulty.HARD ? 50 : 70);
                    }
                    return;
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // keep the skeleton fire rate if the field cannot be read
        }
    }
}
