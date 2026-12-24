package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import fr.frostbreker.onetwentyone.wolf.WolfEvents;
import fr.frostbreker.onetwentyone.wolf.WolfExtras;
import fr.frostbreker.onetwentyone.wolf.WolfVariant;
import fr.frostbreker.onetwentyone.wolf.WolfVoice;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/** The wolf of 1.21: coats, armor, 40 health points when tame, food that heals twice as much and no more halved damage. */
@Mixin(WolfEntity.class)
public abstract class WolfMixin extends TameableEntity implements WolfExtras {
    @Unique
    private static final String ONETWENTYONE_ARMOR = "body_armor_item";
    /** The key of the first releases of this mod, in the persistent data. */
    @Unique
    private static final String ONETWENTYONE_OLD_ARMOR = "onetwentyone_wolf_armor";

    @Unique
    private WolfVariant onetwentyone$variant;
    @Unique
    private WolfVoice onetwentyone$voice;
    @Unique
    private ItemStack onetwentyone$armor;
    @Unique
    private boolean onetwentyone$loading;

    private WolfMixin(EntityType<? extends TameableEntity> type, World level) {
        super(type, level);
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        return super.finalizeSpawn(level, difficulty, reason, WolfEvents.joinPack((WolfEntity) (Object) this, level, data), tag);
    }

    @Override
    public WolfVariant onetwentyone$getVariant() {
        return this.onetwentyone$variant;
    }

    @Override
    public void onetwentyone$setVariant(WolfVariant variant) {
        this.onetwentyone$variant = variant;
    }

    @Override
    public WolfVoice onetwentyone$getVoice() {
        return this.onetwentyone$voice == null ? WolfVoice.CLASSIC : this.onetwentyone$voice;
    }

    @Override
    public void onetwentyone$setVoice(WolfVoice voice) {
        this.onetwentyone$voice = voice;
    }

    @Override
    public ItemStack onetwentyone$getArmor() {
        return this.onetwentyone$armor == null ? ItemStack.EMPTY : this.onetwentyone$armor;
    }

    @Override
    public void onetwentyone$setArmor(ItemStack armor) {
        this.onetwentyone$armor = armor;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void onetwentyone$save(CompoundNBT tag, CallbackInfo info) {
        if (this.onetwentyone$variant != null) {
            tag.putString("variant", "minecraft:" + this.onetwentyone$variant.id());
        }
        tag.putString("sound_variant", "minecraft:" + this.onetwentyone$getVoice().id());
        if (!this.onetwentyone$getArmor().isEmpty()) {
            tag.put(ONETWENTYONE_ARMOR, this.onetwentyone$armor.save(new CompoundNBT()));
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    private void onetwentyone$startLoading(CompoundNBT tag, CallbackInfo info) {
        this.onetwentyone$loading = true;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void onetwentyone$load(CompoundNBT tag, CallbackInfo info) {
        this.onetwentyone$loading = false;
        if (tag.contains("Health", 99)) {
            this.setHealth(tag.getFloat("Health"));
        } else if (this.isTame()) {
            this.setHealth(this.getMaxHealth());
        }
        this.onetwentyone$variant = WolfVariant.byName(tag.getString("variant"));
        this.onetwentyone$voice = WolfVoice.byName(tag.getString("sound_variant"));
        CompoundNBT old = this.getPersistentData();
        if (old.contains(ONETWENTYONE_OLD_ARMOR)) {
            this.onetwentyone$armor = ItemStack.of(old.getCompound(ONETWENTYONE_OLD_ARMOR));
            old.remove(ONETWENTYONE_OLD_ARMOR);
        } else {
            this.onetwentyone$armor = ItemStack.of(tag.getCompound(ONETWENTYONE_ARMOR));
        }
    }

    @Inject(method = "setTame", at = @At("TAIL"))
    private void onetwentyone$strengthen(boolean tame, CallbackInfo info) {
        if (tame) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0D);
            if (!this.onetwentyone$loading) {
                this.setHealth(40.0F);
            }
        }
    }

    @Inject(method = "getBreedOffspring(Lnet/minecraft/world/server/ServerWorld;Lnet/minecraft/entity/AgeableEntity;)Lnet/minecraft/entity/passive/WolfEntity;", at = @At("RETURN"))
    private void onetwentyone$inherit(ServerWorld level, AgeableEntity other, CallbackInfoReturnable<WolfEntity> info) {
        WolfEntity child = info.getReturnValue();
        if (child != null && other instanceof WolfEntity otherWolf) {
            WolfEntity self = (WolfEntity) (Object) this;
            ((WolfExtras) child).onetwentyone$setVariant(WolfExtras.variant(this.random.nextBoolean() ? self : otherWolf));
            ((WolfExtras) child).onetwentyone$setVoice(WolfVoice.random(this.random));
            if (this.isTame()) {
                child.setCollarColor((this.random.nextBoolean() ? self : otherWolf).getCollarColor());
            }
        }
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$armorSound(DamageSource source, CallbackInfoReturnable<SoundEvent> info) {
        if (WolfExtras.absorbs((WolfEntity) (Object) this, source)) {
            info.setReturnValue(ModSounds.WOLF_ARMOR_DAMAGE.get());
        }
    }

    @Inject(method = {"getAmbientSound", "getHurtSound", "getDeathSound"}, at = @At("RETURN"), cancellable = true)
    private void onetwentyone$speak(CallbackInfoReturnable<SoundEvent> info) {
        info.setReturnValue(this.onetwentyone$getVoice().say(info.getReturnValue()));
    }

    /** A wolf whines below half of its health, and that is now 20 points. */
    @ModifyConstant(method = "getAmbientSound", constant = @Constant(floatValue = 10.0F))
    private float onetwentyone$whine(float health) {
        return 20.0F;
    }

    @ModifyConstant(method = "hurt", constant = @Constant(floatValue = 1.0F))
    private float onetwentyone$fullDamage(float added) {
        return 0.0F;
    }

    @ModifyConstant(method = "hurt", constant = @Constant(floatValue = 2.0F))
    private float onetwentyone$noHalf(float divisor) {
        return 1.0F;
    }

    @ModifyArg(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/WolfEntity;heal(F)V"))
    private float onetwentyone$healMore(float amount) {
        return amount * 2.0F;
    }

    @Inject(method = "getTailAngle", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$tail(CallbackInfoReturnable<Float> info) {
        WolfEntity self = (WolfEntity) (Object) this;
        if (!self.isAngry() && this.isTame()) {
            float lost = (this.getMaxHealth() - this.getHealth()) / this.getMaxHealth();
            info.setReturnValue((0.55F - lost * 0.4F) * (float) Math.PI);
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$useArmor(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResultType> info) {
        if (this.level.isClientSide || !this.isTame() || !this.isOwnedBy(player)) {
            return;
        }
        WolfEntity self = (WolfEntity) (Object) this;
        ItemStack held = player.getItemInHand(hand);
        ItemStack armor = this.onetwentyone$getArmor();
        if (Later.is(held, ModItems.WOLF_ARMOR.get()) && armor.isEmpty() && !this.isBaby()) {
            WolfExtras.setArmor(self, Later.copyWithCount(held, 1));
            this.playSound(ModSounds.ARMOR_EQUIP_WOLF.get(), 1.0F, 1.0F);
            if (!player.abilities.instabuild) {
                held.shrink(1);
            }
            info.setReturnValue(ActionResultType.SUCCESS);
        } else if (Later.is(held, Items.SHEARS) && WolfExtras.hasArmor(self)
                && (!net.minecraft.enchantment.EnchantmentHelper.hasBindingCurse(armor) || player.isCreative())) {
            held.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
            this.playSound(ModSounds.ARMOR_UNEQUIP_WOLF.get(), 1.0F, 1.0F);
            WolfExtras.setArmor(self, ItemStack.EMPTY);
            this.spawnAtLocation(armor);
            Progress.grant(player, "husbandry/remove_wolf_armor");
            info.setReturnValue(ActionResultType.SUCCESS);
        } else if (Later.is(held, ModItems.ARMADILLO_SCUTE.get()) && this.isInSittingPose() && WolfExtras.hasArmor(self) && armor.isDamaged()) {
            held.shrink(1);
            this.playSound(ModSounds.WOLF_ARMOR_REPAIR.get(), 1.0F, 1.0F);
            ItemStack repaired = armor.copy();
            repaired.setDamageValue(Math.max(0, armor.getDamageValue() - (int) (armor.getMaxDamage() * 0.125F)));
            WolfExtras.setArmor(self, repaired);
            if (!repaired.isDamaged()) {
                Progress.grant(player, "husbandry/repair_wolf_armor");
            }
            info.setReturnValue(ActionResultType.SUCCESS);
        }
    }
}
