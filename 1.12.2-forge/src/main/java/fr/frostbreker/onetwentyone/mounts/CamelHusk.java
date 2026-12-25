package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.Tag;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** The mount of a husk and a parched. It has no young, and only eats rabbit feet. */
public class CamelHusk extends CamelMount {
    public CamelHusk(World level) {
        super(level);
    }

    @Override
    protected Tag<Item> temptingFood() {
        return MountsOfMayhem.CAMEL_HUSK_FOOD;
    }

    private boolean isMobControlled() {
        return Later.firstPassenger(this) instanceof EntityLiving;
    }

    /** It counts as a monster among those that the world lets in, although it is an animal. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return !(forSpawnCount && this.isNoDespawnRequired()) && type == EnumCreatureType.MONSTER;
    }

    @Override
    public boolean getCanSpawnHere() {
        return MountsOfMayhem.canSpawnOnSurface(this);
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        this.enablePersistence();
        return super.processInteract(player, hand);
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return super.canBeLeashedTo(player) && !this.isMobControlled();
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return Later.is(stack, MountsOfMayhem.CAMEL_HUSK_FOOD);
    }

    @Override
    protected boolean canFallInLove() {
        return false;
    }

    @Override
    public boolean canMateWith(EntityAnimal other) {
        return false;
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        return null;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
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
    protected SoundEvent getSaddleSound() {
        return ModSounds.CAMEL_HUSK_SADDLE.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
        this.playSound((block.getSoundType(this.world.getBlockState(pos), this.world, pos, this) == SoundType.SAND ? ModSounds.CAMEL_HUSK_STEP_SAND : ModSounds.CAMEL_HUSK_STEP).get(), 0.4F, 1.0F);
    }

    @Override
    protected SoundEvent sitSound() {
        return ModSounds.CAMEL_HUSK_SIT.get();
    }

    @Override
    protected SoundEvent standSound() {
        return ModSounds.CAMEL_HUSK_STAND.get();
    }

    @Override
    protected SoundEvent dashSound() {
        return ModSounds.CAMEL_HUSK_DASH.get();
    }

    @Override
    protected SoundEvent dashReadySound() {
        return ModSounds.CAMEL_HUSK_DASH_READY.get();
    }

    @Override
    protected ResourceLocation getLootTable() {
        return OneTwentyOneMod.id("entities/camel_husk");
    }
}
