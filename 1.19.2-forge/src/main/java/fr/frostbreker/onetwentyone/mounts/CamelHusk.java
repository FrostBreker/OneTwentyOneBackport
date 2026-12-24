package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The mount of a husk and a parched. It has no young, and only eats rabbit feet. */
public class CamelHusk extends CamelMount {
    public CamelHusk(EntityType<? extends CamelHusk> type, Level level) {
        super(type, level);
    }

    @Override
    protected Ingredient temptingFood() {
        return Ingredient.of(MountsOfMayhem.CAMEL_HUSK_FOOD);
    }

    private boolean isMobControlled() {
        return this.getFirstPassenger() instanceof Mob;
    }

    /** A husk needs no saddle. */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return !this.steeredByMob && this.getFirstPassenger() instanceof Mob rider ? rider : super.getControllingPassenger();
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
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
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
