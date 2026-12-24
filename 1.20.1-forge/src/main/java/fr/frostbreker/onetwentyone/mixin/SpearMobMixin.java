package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.mounts.spear.SpearGoal;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Some zombies come with a spear, and they know how to use it. */
@Mixin({Zombie.class, ZombifiedPiglin.class})
public abstract class SpearMobMixin extends Monster {
    protected SpearMobMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "addBehaviourGoals", at = @At("TAIL"))
    private void onetwentyone$learnSpear(CallbackInfo info) {
        this.goalSelector.addGoal(1, new SpearGoal(this));
    }

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void onetwentyone$takeSpear(RandomSource random, DifficultyInstance difficulty, CallbackInfo info) {
        if (!BackportCapabilities.isFeatureEnabled(MountsOfMayhem.FEATURE)) {
            return;
        }
        ItemStack weapon = this.getMainHandItem();
        if (weapon.is(Items.IRON_SWORD) && random.nextBoolean()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
        } else if (weapon.is(Items.GOLDEN_SWORD) && random.nextInt(20) == 0) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.GOLDEN_SPEAR.get()));
        }
    }
}
