package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.mounts.spear.SpearGoal;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.monster.ZombifiedPiglinEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Some zombies come with a spear, and they know how to use it. */
@Mixin({ZombieEntity.class, ZombifiedPiglinEntity.class})
public abstract class SpearMobMixin extends MonsterEntity {
    protected SpearMobMixin(EntityType<? extends MonsterEntity> type, World level) {
        super(type, level);
    }

    @Inject(method = "addBehaviourGoals", at = @At("TAIL"))
    private void onetwentyone$learnSpear(CallbackInfo info) {
        this.goalSelector.addGoal(1, new SpearGoal(this));
    }

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void onetwentyone$takeSpear(DifficultyInstance difficulty, CallbackInfo info) {
        if (!BackportCapabilities.isFeatureEnabled(MountsOfMayhem.FEATURE)) {
            return;
        }
        ItemStack weapon = this.getMainHandItem();
        if (Later.is(weapon, Items.IRON_SWORD) && random.nextBoolean()) {
            this.setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
        } else if (Later.is(weapon, Items.GOLDEN_SWORD) && random.nextInt(20) == 0) {
            this.setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(MountsOfMayhem.GOLDEN_SPEAR.get()));
        }
    }
}
