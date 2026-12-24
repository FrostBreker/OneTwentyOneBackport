package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.PigAccessor;
import fr.frostbreker.onetwentyone.mixin.StriderAccessor;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gameevent.GameEvent;

/** Shears take saddles, armors, carpets and harnesses off animals nobody rides. */
final class EquipmentShearing {
    private static final int SADDLE_SLOT = 400;
    private static final int ARMOR_SLOT = 401;

    private EquipmentShearing() {
    }

    static boolean shear(Mob mob, Player player) {
        if (mob.isVehicle()) {
            return false;
        }
        boolean client = mob.level().isClientSide;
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
        if (mob instanceof Pig pig && pig.isSaddled()) {
            return drop(mob, player, new ItemStack(Items.SADDLE), ModSounds.SADDLE_UNEQUIP.get(), client ? () -> { } : () -> ((PigAccessor) pig).getSteering().setSaddle(false));
        }
        if (mob instanceof Strider strider && strider.isSaddled()) {
            return drop(mob, player, new ItemStack(Items.SADDLE), ModSounds.SADDLE_UNEQUIP.get(),
                    client ? () -> { } : () -> ((StriderAccessor) strider).getSteering().setSaddle(false));
        }
        if (mob instanceof AbstractHorse horse) {
            if (client) {
                // The client does not know the inventory of a horse, only its saddle.
                return horse.isSaddled() || horse.isWearingArmor();
            }
            SlotAccess armor = horse.getSlot(ARMOR_SLOT);
            if (!armor.get().isEmpty() && (!EnchantmentHelper.hasBindingCurse(armor.get()) || player.isCreative())) {
                return drop(mob, player, armor.get(), (horse instanceof Llama ? ModSounds.LLAMA_CARPET_UNEQUIP : ModSounds.HORSE_ARMOR_UNEQUIP).get(), () -> armor.set(ItemStack.EMPTY));
            }
            SlotAccess saddle = horse.getSlot(SADDLE_SLOT);
            if (!saddle.get().isEmpty()) {
                return drop(mob, player, saddle.get(), ModSounds.SADDLE_UNEQUIP.get(), () -> saddle.set(ItemStack.EMPTY));
            }
        }
        return false;
    }

    private static boolean drop(Mob mob, Player player, ItemStack stack, SoundEvent sound, Runnable takeOff) {
        if (!mob.level().isClientSide) {
            ItemStack dropped = stack.copy();
            takeOff.run();
            mob.gameEvent(GameEvent.SHEAR, player);
            mob.playSound(sound, 1.0F, 1.0F);
            mob.spawnAtLocation(dropped, mob.getBbHeight());
        }
        return true;
    }
}
