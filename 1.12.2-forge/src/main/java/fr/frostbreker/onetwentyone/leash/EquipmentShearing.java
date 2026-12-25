package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.Nether;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.HorseArmorType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** Shears take saddles, armors, carpets and harnesses off animals nobody rides. */
final class EquipmentShearing {
    private static final int SADDLE_SLOT = 0;
    private static final int ARMOR_SLOT = 1;

    private EquipmentShearing() {
    }

    static boolean shear(EntityLiving mob, EntityPlayer player) {
        if (mob.isBeingRidden()) {
            return false;
        }
        boolean client = mob.world.isRemote;
        if (mob instanceof HappyGhast ghast && ghast.hasHarness()) {
            return drop(mob, player, ghast.getHarness(), ModSounds.HAPPY_GHAST_UNEQUIP.get(), client ? () -> { } : () -> ghast.setHarness(ItemStack.EMPTY));
        }
        if (mob instanceof AbstractNautilus nautilus) {
            if (client) {
                return nautilus.isHorseSaddled() || !nautilus.getArmor().isEmpty();
            }
            ItemStack armor = nautilus.getArmor();
            if (!armor.isEmpty() && (!EnchantmentHelper.hasBindingCurse(armor) || player.isCreative())) {
                return drop(mob, player, armor, ModSounds.ARMOR_UNEQUIP_NAUTILUS.get(), () -> nautilus.getInventory().setInventorySlotContents(AbstractNautilus.ARMOR_SLOT, ItemStack.EMPTY));
            }
            return nautilus.isHorseSaddled() && drop(mob, player, nautilus.getInventory().getStackInSlot(AbstractNautilus.SADDLE_SLOT), ModSounds.SADDLE_UNEQUIP.get(),
                    () -> nautilus.getInventory().setInventorySlotContents(AbstractNautilus.SADDLE_SLOT, ItemStack.EMPTY));
        }
        if (mob instanceof EntityPig pig && pig.getSaddled()) {
            return drop(mob, player, new ItemStack(Items.SADDLE), ModSounds.SADDLE_UNEQUIP.get(), client ? () -> { } : () -> pig.setSaddled(false));
        }
        if (Nether.isSaddledStrider(mob)) {
            return drop(mob, player, new ItemStack(Items.SADDLE), ModSounds.SADDLE_UNEQUIP.get(), client ? () -> { } : () -> Nether.unsaddleStrider(mob));
        }
        if (mob instanceof AbstractHorse horse) {
            if (client) {
                // The client does not know the inventory of a horse, only its saddle.
                return horse.isHorseSaddled() || horse instanceof EntityHorse armored && armored.getHorseArmorType() != HorseArmorType.NONE || horse instanceof EntityLlama llama && llama.getColor() != null;
            }
            IInventory inventory = ReflectionHelper.getPrivateValue(AbstractHorse.class, horse, "horseChest", "field_110296_bG");
            ItemStack armor = inventory.getSizeInventory() > ARMOR_SLOT ? inventory.getStackInSlot(ARMOR_SLOT) : ItemStack.EMPTY;
            if (!armor.isEmpty() && (!EnchantmentHelper.hasBindingCurse(armor) || player.isCreative())) {
                return drop(mob, player, armor, (horse instanceof EntityLlama ? ModSounds.LLAMA_CARPET_UNEQUIP : ModSounds.HORSE_ARMOR_UNEQUIP).get(),
                        () -> inventory.setInventorySlotContents(ARMOR_SLOT, ItemStack.EMPTY));
            }
            ItemStack saddle = inventory.getStackInSlot(SADDLE_SLOT);
            if (!saddle.isEmpty()) {
                return drop(mob, player, saddle, ModSounds.SADDLE_UNEQUIP.get(), () -> inventory.setInventorySlotContents(SADDLE_SLOT, ItemStack.EMPTY));
            }
        }
        return false;
    }

    private static boolean drop(EntityLiving mob, EntityPlayer player, ItemStack stack, SoundEvent sound, Runnable takeOff) {
        if (!mob.world.isRemote) {
            ItemStack dropped = stack.copy();
            takeOff.run();
            GameEvent.post(mob, GameEvent.SHEAR, player);
            mob.playSound(sound, 1.0F, 1.0F);
            mob.entityDropItem(dropped, mob.height);
        }
        return true;
    }
}
