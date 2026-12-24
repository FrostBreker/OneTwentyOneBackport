package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

/** The mount of a husk and a parched. It has no young, and only eats rabbit feet. */
public class CamelHusk extends CamelMount {
    public CamelHusk(EntityType<? extends CamelHusk> type, World level) {
        super(type, level);
    }

    @Override
    protected Ingredient temptingFood() {
        return Ingredient.of(MountsOfMayhem.CAMEL_HUSK_FOOD);
    }

    private boolean isMobControlled() {
        return Later.firstPassenger(this) instanceof MobEntity;
    }

    /** A husk needs no saddle. */
    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return !this.steeredByMob && Later.firstPassenger(this) instanceof MobEntity rider ? rider : super.getControllingPassenger();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        this.setPersistenceRequired();
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return super.canBeLeashed(player) && !this.isMobControlled();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return Later.is(stack, MountsOfMayhem.CAMEL_HUSK_FOOD);
    }

    @Override
    public boolean canMate(AnimalEntity other) {
        return false;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity other) {
        return null;
    }

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.UNDEAD;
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
    protected SoundEvent getSaddleSoundEvent() {
        return ModSounds.CAMEL_HUSK_SADDLE.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound((state.is(BlockTags.SAND) ? ModSounds.CAMEL_HUSK_STEP_SAND : ModSounds.CAMEL_HUSK_STEP).get(), 0.4F, 1.0F);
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
}
