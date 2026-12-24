package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.leash.BoatLeash;
import fr.frostbreker.onetwentyone.leash.Leashes;
import fr.frostbreker.onetwentyone.leash.Tied;
import fr.frostbreker.onetwentyone.spring.Climate;
import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/** The new leashes: see {@link Leashes}. */
@Mixin(MobEntity.class)
public abstract class MobMixin implements Tied {
    @Shadow
    private Entity leashHolder;
    @Unique
    private Entity onetwentyone$before;
    @Unique
    private double onetwentyone$spin;

    /** The farm animals of 1.21.5 look like the place where they appear. */
    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void onetwentyone$suitClimate(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData data, CompoundNBT tag,
                                          CallbackInfoReturnable<ILivingEntityData> info) {
        MobEntity mob = (MobEntity) (Object) this;
        if (ClimateAnimal.isFarmAnimal(mob) && SpringToLife.isEnabled()) {
            ClimateAnimal.set((AnimalEntity) mob, Climate.of(Later.biomeAt(level, mob.blockPosition())));
        }
    }

    @Shadow
    @Nullable
    public abstract Entity getLeashHolder();

    @Shadow
    public abstract boolean isLeashed();

    @Shadow
    public abstract boolean canBeLeashed(PlayerEntity player);

    @Shadow
    public abstract void setLeashedTo(Entity holder, boolean broadcast);

    @Shadow
    public abstract void dropLeash(boolean broadcast, boolean drop);

    @Nullable
    @Override
    public Entity onetwentyone$getHolder() {
        return this.getLeashHolder();
    }

    @Override
    public void onetwentyone$tieTo(Entity holder) {
        this.setLeashedTo(holder, true);
    }

    @Override
    public void onetwentyone$untie(boolean dropLead) {
        this.dropLeash(true, dropLead);
    }

    @Override
    public boolean onetwentyone$canBeTied(PlayerEntity player) {
        return this.isLeashed() || this.canBeLeashed(player);
    }

    @Override
    public double onetwentyone$getSpin() {
        return this.onetwentyone$spin;
    }

    @Override
    public void onetwentyone$setSpin(double spin) {
        this.onetwentyone$spin = spin;
    }

    @Inject(method = {"dropLeash", "setLeashedTo"}, at = @At("HEAD"))
    private void onetwentyone$remember(CallbackInfo info) {
        this.onetwentyone$before = this.leashHolder;
    }

    @Inject(method = {"dropLeash", "setLeashedTo"}, at = @At("TAIL"))
    private void onetwentyone$release(CallbackInfo info) {
        Entity before = this.onetwentyone$before;
        this.onetwentyone$before = null;
        if (before != null && before != this.leashHolder && !before.level.isClientSide) {
            if (this.leashHolder == null) {
                Later.clearRestriction((MobEntity) (Object) this);
                this.onetwentyone$spin = 0.0D;
            }
            Leashes.released(before);
        }
    }

    @Inject(method = "tickLeash", at = @At("TAIL"))
    private void onetwentyone$pull(CallbackInfo info) {
        Leashes.tick((MobEntity) (Object) this);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void onetwentyone$saveBoat(CompoundNBT tag, CallbackInfo info) {
        if (this.leashHolder instanceof BoatEntity) {
            tag.put("Leash", BoatLeash.save(this.leashHolder));
        }
    }
}
