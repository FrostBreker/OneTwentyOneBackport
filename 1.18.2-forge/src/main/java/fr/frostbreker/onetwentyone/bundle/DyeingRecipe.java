package fr.frostbreker.onetwentyone.bundle;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistryEntry;

/** Changes an item into another one that keeps its contents. */
public class DyeingRecipe extends ShapelessRecipe {
    private final ItemStack result;

    public DyeingRecipe(ResourceLocation id, String group, ItemStack result, Ingredient input, Ingredient material) {
        super(id, group, result, NonNullList.of(Ingredient.EMPTY, input, material));
        this.result = result;
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        return super.matches(grid, level) && grid.countItem(this.result.getItem()) == 0;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid) {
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
    public RecipeSerializer<?> getSerializer() {
        return Bundles.DYEING.get();
    }

    public static class Serializer extends ForgeRegistryEntry<RecipeSerializer<?>> implements RecipeSerializer<DyeingRecipe> {
        @Override
        public DyeingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new DyeingRecipe(id, GsonHelper.getAsString(json, "group", ""), ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")), Ingredient.fromJson(json.get("input")), Ingredient.fromJson(json.get("material")));
        }

        @Override
        public DyeingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new DyeingRecipe(id, buffer.readUtf(), buffer.readItem(), Ingredient.fromNetwork(buffer), Ingredient.fromNetwork(buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, DyeingRecipe recipe) {
            buffer.writeUtf(recipe.getGroup());
            buffer.writeItem(recipe.result);
            recipe.getIngredients().forEach(ingredient -> ingredient.toNetwork(buffer));
        }
    }
}
