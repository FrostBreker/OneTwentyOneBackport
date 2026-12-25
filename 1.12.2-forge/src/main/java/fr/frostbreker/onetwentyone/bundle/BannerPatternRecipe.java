package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemBanner;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.BannerPattern;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.oredict.DyeUtils;
import net.minecraftforge.registries.IForgeRegistryEntry;

import javax.annotation.Nullable;

/** A banner, a banner pattern of the mod and a dye. */
public class BannerPatternRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    private static final int MOST_PATTERNS = 6;

    private static @Nullable EnumDyeColor color(ItemStack stack) {
        return DyeUtils.colorFromStack(stack).orElse(null);
    }

    @Override
    public boolean matches(InventoryCrafting grid, World level) {
        return !this.getCraftingResult(grid).isEmpty();
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack banner = ItemStack.EMPTY;
        BannerPattern pattern = null;
        EnumDyeColor dye = null;
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            EnumDyeColor color = color(stack);
            if (stack.getItem() instanceof ItemBanner && banner.isEmpty()) {
                banner = stack;
            } else if (stack.getItem() instanceof BannerPatternItem item && pattern == null) {
                pattern = item.getPattern();
            } else if (color != null && dye == null) {
                dye = color;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (banner.isEmpty() || pattern == null || dye == null || TileEntityBanner.getPatterns(banner) >= MOST_PATTERNS) {
            return ItemStack.EMPTY;
        }
        ItemStack result = Later.copyWithCount(banner, 1);
        NBTTagCompound data = result.getOrCreateSubCompound("BlockEntityTag");
        NBTTagList patterns = data.getTagList("Patterns", Constants.NBT.TAG_COMPOUND);
        NBTTagCompound added = new NBTTagCompound();
        added.setString("Pattern", pattern.getHashname());
        added.setInteger("Color", dye.getDyeDamage());
        patterns.appendTag(added);
        data.setTag("Patterns", patterns);
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting grid) {
        NonNullList<ItemStack> left = NonNullList.withSize(grid.getSizeInventory(), ItemStack.EMPTY);
        for (int slot = 0; slot < left.size(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            left.set(slot, stack.getItem() instanceof BannerPatternItem ? Later.copyWithCount(stack, 1) : ForgeHooks.getContainerItem(stack));
        }
        return left;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isDynamic() {
        return true;
    }
}
