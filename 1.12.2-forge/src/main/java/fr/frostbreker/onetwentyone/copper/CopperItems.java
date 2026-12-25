package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

/** The copper tools and what they are made with. */
public final class CopperItems {
    /** Between stone and iron. */
    public static final Item.ToolMaterial TOOLS = EnumHelper.addToolMaterial("ONETWENTYONE_COPPER", 1, 190, 5.0F, 1.0F, 13);
    /** Between leather and iron. The game counts from the boots to the helmet. */
    static final ItemArmor.ArmorMaterial ARMOR = EnumHelper.addArmorMaterial("ONETWENTYONE_COPPER", "onetwentyone:copper", 11, new int[]{1, 3, 4, 2}, 8,
            ModSounds.ARMOR_EQUIP_COPPER.get(), 0.0F);

    private CopperItems() {
    }

    static void setRepairItem() {
        ItemStack ingot = new ItemStack(Cliffs.item("copper_ingot"));
        if (!ingot.isEmpty()) {
            TOOLS.setRepairItem(ingot);
            ARMOR.setRepairItem(ingot);
        }
    }

    /** The constructors of the game are not public. */
    static final class Pickaxe extends ItemPickaxe {
        Pickaxe() {
            super(TOOLS);
        }
    }

    static final class Axe extends ItemAxe {
        Axe() {
            super(TOOLS, 8.0F, -3.2F);
        }
    }
}
