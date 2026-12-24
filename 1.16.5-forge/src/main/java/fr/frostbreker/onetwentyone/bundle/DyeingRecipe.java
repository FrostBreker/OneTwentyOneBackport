package fr.frostbreker.onetwentyone.bundle;

import com.google.gson.JsonObject;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.crafting.ShapelessRecipe;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.registries.ForgeRegistryEntry;

/** Changes an item into another one that keeps its contents. */
public class DyeingRecipe extends ShapelessRecipe {
    private final ItemStack result;

    public DyeingRecipe(ResourceLocation id, String group, ItemStack result, Ingredient input, Ingredient material) {
        super(id, group, result, NonNullList.of(Ingredient.EMPTY, input, material));
        this.result = result;
    }

    @Override
    public boolean matches(CraftingInventory grid, World level) {
        return super.matches(grid, level) && grid.countItem(this.result.getItem()) == 0;
    }

    @Override
    public ItemStack assemble(CraftingInventory grid) {
        ItemStack result = super.assemble(grid);
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack stack = grid.getItem(i);
            if (!stack.isEmpty() && this.getIngredients().get(0).test(stack) && stack.hasTag()) {
                result.setTag(stack.getTag().copy());
            }
        }
        return result;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return Bundles.DYEING.get();
    }

    public static class Serializer extends ForgeRegistryEntry<IRecipeSerializer<?>> implements IRecipeSerializer<DyeingRecipe> {
        @Override
        public DyeingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new DyeingRecipe(id, JSONUtils.getAsString(json, "group", ""), ShapedRecipe.itemFromJson(JSONUtils.getAsJsonObject(json, "result")), Ingredient.fromJson(json.get("input")), Ingredient.fromJson(json.get("material")));
        }

        @Override
        public DyeingRecipe fromNetwork(ResourceLocation id, PacketBuffer buffer) {
            return new DyeingRecipe(id, buffer.readUtf(), buffer.readItem(), Ingredient.fromNetwork(buffer), Ingredient.fromNetwork(buffer));
        }

        @Override
        public void toNetwork(PacketBuffer buffer, DyeingRecipe recipe) {
            buffer.writeUtf(recipe.getGroup());
            buffer.writeItem(recipe.result);
            recipe.getIngredients().forEach(ingredient -> ingredient.toNetwork(buffer));
        }
    }
}
