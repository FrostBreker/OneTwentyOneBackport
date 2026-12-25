package fr.frostbreker.onetwentyone.util;

import fr.frostbreker.onetwentyone.common.compat.Flat;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** Things that another backport adds to this version of the game. */
public final class Siblings {
    public static final ResourceLocation BRUSH = new ResourceLocation("onetwenty", "brush");
    public static final ResourceLocation CAMEL = new ResourceLocation("onetwenty", "camel");
    public static final ResourceLocation SNIFFER = new ResourceLocation("onetwenty", "sniffer");
    public static final ResourceLocation DECORATED_POT = new ResourceLocation("onetwenty", "decorated_pot");
    private static final String[] MODS = {"onetwenty", "wildupdate", "cavesandcliffs", "netherite"};

    private Siblings() {
    }

    /** One item of this later name in the game or in a sibling, or the empty stack. A name without a namespace is one of the game. */
    public static ItemStack stack(String name) {
        ItemStack found = Flat.item(name.indexOf(':') < 0 ? "minecraft:" + name : name);
        String path = name.substring(name.indexOf(':') + 1);
        for (int i = 0; found.isEmpty() && i < MODS.length; i++) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MODS[i], path));
            if (item != null && item != Items.AIR) {
                found = new ItemStack(item);
            }
        }
        return found;
    }

    /** The item of this name in the game or in a sibling, or air. */
    public static Item find(String name) {
        return stack(name).getItem();
    }

    public static boolean isBrush(ItemStack stack) {
        return BRUSH.equals(stack.getItem().getRegistryName());
    }
}
