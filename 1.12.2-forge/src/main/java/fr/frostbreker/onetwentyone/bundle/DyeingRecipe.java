package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreIngredient;

import java.util.ArrayList;
import java.util.List;

/** Dyes a bundle, which keeps its contents. */
public class DyeingRecipe extends ShapelessRecipes {
    public DyeingRecipe(EnumDyeColor color, Item result) {
        super(OneTwentyOneMod.MOD_ID + ":bundle_dye", new ItemStack(result), NonNullList.from(Ingredient.EMPTY, bundles(result), new OreIngredient(ore(color))));
    }

    private static Ingredient bundles(Item result) {
        List<Item> bundles = new ArrayList<>();
        bundles.add(Bundles.BUNDLE.get());
        Bundles.DYED.values().forEach(bundle -> bundles.add(bundle.get()));
        bundles.remove(result);
        return Ingredient.fromItems(bundles.toArray(new Item[0]));
    }

    private static String ore(EnumDyeColor color) {
        String name = color == EnumDyeColor.SILVER ? "lightGray" : color.getTranslationKey();
        return "dye" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    @Override
    public boolean matches(InventoryCrafting grid, World level) {
        return Bundles.isEnabled() && super.matches(grid, level);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack result = super.getCraftingResult(grid);
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack.getItem() instanceof BundleItem && stack.hasTagCompound()) {
                result.setTagCompound(stack.getTagCompound().copy());
            }
        }
        return result;
    }
}
