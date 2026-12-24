package fr.frostbreker.onetwentyone.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/** Things that another backport adds to this version of the game. */
public final class Siblings {
    public static final ResourceLocation BRUSH = new ResourceLocation("onetwenty", "brush");
    public static final ResourceLocation CAMEL = new ResourceLocation("onetwenty", "camel");
    public static final ResourceLocation SNIFFER = new ResourceLocation("onetwenty", "sniffer");
    public static final ResourceLocation DECORATED_POT = new ResourceLocation("onetwenty", "decorated_pot");

    private static final String[] MODS = {"onetwenty", "wildupdate", "cavesandcliffs"};

    private Siblings() {
    }

    /** The item of this name in the game or in a sibling, or air. A name without a namespace is one of the game. */
    public static Item find(String name) {
        ResourceLocation id = new ResourceLocation(name);
        Item item = ForgeRegistries.ITEMS.getValue(id);
        for (int i = 0; (item == null || item == Items.AIR) && i < MODS.length; i++) {
            item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MODS[i], id.getPath()));
        }
        return item == null ? Items.AIR : item;
    }

    public static boolean isBrush(ItemStack stack) {
        return BRUSH.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }
}
