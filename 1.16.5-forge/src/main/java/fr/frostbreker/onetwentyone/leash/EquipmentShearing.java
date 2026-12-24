package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.AbstractHorseInvoker;
import fr.frostbreker.onetwentyone.mixin.PigAccessor;
import fr.frostbreker.onetwentyone.mixin.StriderAccessor;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.StriderEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.horse.LlamaEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.SoundEvent;

/** Shears take saddles, armors, carpets and harnesses off animals nobody rides. */
final class EquipmentShearing {
    private static final int SADDLE_SLOT = 0;
    private static final int ARMOR_SLOT = 1;

    private EquipmentShearing() {
    }

    static boolean shear(MobEntity mob, PlayerEntity player) {
        if (mob.isVehicle()) {
            return false;
        }
        boolean client = mob.level.isClientSide;
        if (mob instanceof HappyGhast ghast && ghast.hasHarness()) {
            return drop(mob, player, ghast.getHarness(), ModSounds.HAPPY_GHAST_UNEQUIP.get(), client ? () -> { } : () -> ghast.setHarness(ItemStack.EMPTY));
        }
        if (mob instanceof AbstractNautilus nautilus) {
            if (client) {
                return nautilus.isSaddled() || !nautilus.getArmor().isEmpty();
            }
            ItemStack armor = nautilus.getArmor();
            if (!armor.isEmpty() && (!EnchantmentHelper.hasBindingCurse(armor) || player.isCreative())) {
                return drop(mob, player, armor, ModSounds.ARMOR_UNEQUIP_NAUTILUS.get(), () -> nautilus.getInventory().setItem(AbstractNautilus.ARMOR_SLOT, ItemStack.EMPTY));
            }
            return nautilus.isSaddled() && drop(mob, player, nautilus.getInventory().getItem(AbstractNautilus.SADDLE_SLOT), ModSounds.SADDLE_UNEQUIP.get(),
                    () -> nautilus.getInventory().setItem(AbstractNautilus.SADDLE_SLOT, ItemStack.EMPTY));
        }
        if (mob instanceof PigEntity pig && pig.isSaddled()) {
            return drop(mob, player, new ItemStack(Items.SADDLE), ModSounds.SADDLE_UNEQUIP.get(), client ? () -> { } : () -> ((PigAccessor) pig).getSteering().setSaddle(false));
        }
        if (mob instanceof StriderEntity strider && strider.isSaddled()) {
            return drop(mob, player, new ItemStack(Items.SADDLE), ModSounds.SADDLE_UNEQUIP.get(),
                    client ? () -> { } : () -> ((StriderAccessor) strider).getSteering().setSaddle(false));
        }
        if (mob instanceof AbstractHorseEntity horse) {
            if (client) {
                // The client does not know the inventory of a horse, only its saddle.
                return horse.isSaddled() || horse.isWearingArmor();
            }
            Inventory inventory = ((AbstractHorseInvoker) horse).onetwentyone$getInventory();
            ItemStack armor = inventory.getContainerSize() > ARMOR_SLOT ? inventory.getItem(ARMOR_SLOT) : ItemStack.EMPTY;
            if (!armor.isEmpty() && (!EnchantmentHelper.hasBindingCurse(armor) || player.isCreative())) {
                return drop(mob, player, armor, (horse instanceof LlamaEntity ? ModSounds.LLAMA_CARPET_UNEQUIP : ModSounds.HORSE_ARMOR_UNEQUIP).get(),
                        () -> inventory.setItem(ARMOR_SLOT, ItemStack.EMPTY));
            }
            ItemStack saddle = inventory.getItem(SADDLE_SLOT);
            if (!saddle.isEmpty()) {
                return drop(mob, player, saddle, ModSounds.SADDLE_UNEQUIP.get(), () -> inventory.setItem(SADDLE_SLOT, ItemStack.EMPTY));
            }
        }
        return false;
    }

    private static boolean drop(MobEntity mob, PlayerEntity player, ItemStack stack, SoundEvent sound, Runnable takeOff) {
        if (!mob.level.isClientSide) {
            ItemStack dropped = stack.copy();
            takeOff.run();
            GameEvent.post(mob, GameEvent.SHEAR, player);
            mob.playSound(sound, 1.0F, 1.0F);
            mob.spawnAtLocation(dropped, mob.getBbHeight());
        }
        return true;
    }
}
