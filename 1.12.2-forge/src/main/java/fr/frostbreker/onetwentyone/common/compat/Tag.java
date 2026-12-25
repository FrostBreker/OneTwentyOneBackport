package fr.frostbreker.onetwentyone.common.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Tags of the later versions, read from data/onetwentyone/tags.json on first use. */
public final class Tag<T> {
    private static JsonObject file;
    private final String kind;
    private final String name;
    private final Map<Object, Set<Integer>> values = new HashMap<>();
    private boolean loaded;

    private Tag(String kind, String name) {
        this.kind = kind;
        this.name = name;
    }

    public static Tag<Block> block(String name) {
        return new Tag<>("blocks", name);
    }

    public static Tag<Item> item(String name) {
        return new Tag<>("items", name);
    }

    public static Tag<Entity> entity(String name) {
        return new Tag<>("entity_types", name);
    }

    private Map<Object, Set<Integer>> values() {
        if (this.loaded) {
            return this.values;
        }
        synchronized (Tag.class) {
            if (file == null) {
                file = Gen.json("/data/onetwentyone/tags.json");
            }
            if (!this.loaded) {
                for (JsonElement element : file.getAsJsonObject(this.kind).getAsJsonArray("onetwentyone:" + this.name)) {
                    this.add(element.getAsString());
                }
                this.loaded = true;
            }
        }
        return this.values;
    }

    private void add(String id) {
        if (this.kind.equals("entity_types")) {
            this.values.put(new ResourceLocation(id), new HashSet<>());
        } else if (this.kind.equals("items")) {
            ItemStack stack = Flat.item(id);
            if (!stack.isEmpty()) {
                this.values.computeIfAbsent(stack.getItem(), k -> new HashSet<>()).add(stack.getMetadata());
            }
        } else {
            IBlockState state = Flat.state(id, new HashMap<>());
            if (state != null) {
                this.values.put(state.getBlock(), new HashSet<>());
            }
        }
    }

    public boolean contains(IBlockState state) {
        return this.values().containsKey(state.getBlock());
    }

    /** Items with subtypes also compare the damage value. */
    public boolean contains(ItemStack stack) {
        Set<Integer> metas = stack.isEmpty() ? null : this.values().get(stack.getItem());
        return metas != null && (!stack.getHasSubtypes() || metas.contains(stack.getMetadata()));
    }

    public boolean contains(Entity entity) {
        ResourceLocation id = EntityList.getKey(entity);
        return id != null && this.values().containsKey(id);
    }

    /** One stack per entry, for the item tags. */
    public java.util.List<ItemStack> stacks() {
        java.util.List<ItemStack> list = new java.util.ArrayList<>();
        this.values().forEach((item, metas) -> metas.forEach(meta -> list.add(new ItemStack((Item) item, 1, meta))));
        return list;
    }
}
