package fr.frostbreker.onetwentyone.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.Flat;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

/** Reads the loot tables of the mod, which have the format of the later versions. */
public final class Loot {
    private static final Map<String, JsonObject> TABLES = new HashMap<>();
    private static final JsonObject NONE = new JsonObject();

    private Loot() {
    }

    /** What the conditions and functions can ask for. */
    public static final class Context {
        public final Random random;
        public float luck;
        @Nullable
        public IBlockState state;
        /** The name of the block entity that breaks. */
        @Nullable
        public IWorldNameable named;
        public ItemStack tool = ItemStack.EMPTY;
        /** The mob that dies. */
        @Nullable
        public Entity entity;
        @Nullable
        public DamageSource source;
        public boolean killedByPlayer;
        public int looting;

        public Context(Random random) {
            this.random = random;
        }
    }

    // --- tables -------------------------------------------------------------------------------------------------

    private static JsonObject table(ResourceLocation id) {
        return TABLES.computeIfAbsent(id.toString(), name -> {
            String path = "/data/" + id.getNamespace() + "/loot_tables/" + id.getPath() + ".json";
            return Loot.class.getResource(path) == null ? NONE : Gen.json(path);
        });
    }

    public static boolean exists(ResourceLocation id) {
        return table(id) != NONE;
    }

    /** The items that the table gives, in stacks of a legal size. */
    public static List<ItemStack> roll(ResourceLocation id, Context context) {
        List<ItemStack> all = new ArrayList<>();
        table(id, context, all);
        List<ItemStack> legal = new ArrayList<>();
        for (ItemStack stack : all) {
            while (!stack.isEmpty()) {
                legal.add(stack.splitStack(Math.min(stack.getCount(), stack.getMaxStackSize())));
            }
        }
        return legal;
    }

    private static void table(ResourceLocation id, Context context, List<ItemStack> output) {
        JsonObject table = table(id);
        if (table == NONE) {
            LootTable old = OldTables.get(id);
            if (old != null) {
                output.addAll(old.generateLootForPools(context.random, OldTables.context(context)));
            }
            return;
        }
        for (JsonElement element : array(table, "pools")) {
            JsonObject pool = element.getAsJsonObject();
            if (!test(pool, context)) {
                continue;
            }
            int rolls = number(pool.get("rolls"), context.random) + MathHelper.floor(pool.has("bonus_rolls") ? decimal(pool.get("bonus_rolls"), context.random) * context.luck : 0.0F);
            for (int i = 0; i < rolls; i++) {
                List<ItemStack> given = new ArrayList<>();
                pick(array(pool, "entries"), context, given);
                given.forEach(stack -> add(output, change(stack, pool, context)));
            }
        }
    }

    private static void add(List<ItemStack> output, ItemStack stack) {
        if (!stack.isEmpty()) {
            output.add(stack);
        }
    }

    private static String kind(JsonObject object, String key) {
        String name = object.get(key).getAsString();
        return name.startsWith("minecraft:") ? name.substring(10) : name;
    }

    private static Iterable<JsonElement> array(JsonObject object, String key) {
        return object.has(key) ? object.getAsJsonArray(key) : new JsonArray();
    }

    // --- entries ------------------------------------------------------------------------------------------------

    /** One of the entries whose conditions are met, by their weights. */
    private static void pick(Iterable<JsonElement> entries, Context context, List<ItemStack> output) {
        List<JsonObject> choices = new ArrayList<>();
        for (JsonElement element : entries) {
            JsonObject entry = chosen(element.getAsJsonObject(), context);
            if (entry != null) {
                choices.add(entry);
            }
        }
        int total = choices.stream().mapToInt(entry -> weight(entry, context)).sum();
        if (total <= 0) {
            return;
        }
        int left = context.random.nextInt(total);
        for (JsonObject entry : choices) {
            left -= weight(entry, context);
            if (left < 0) {
                give(entry, context, output);
                return;
            }
        }
    }

    private static int weight(JsonObject entry, Context context) {
        return Math.max(0, MathHelper.floor(Gen.getInt(entry, "weight", 1) + Gen.getInt(entry, "quality", 0) * context.luck));
    }

    /** The entry itself, or the first possible child of a list of alternatives. */
    @Nullable
    private static JsonObject chosen(JsonObject entry, Context context) {
        if (!test(entry, context)) {
            return null;
        }
        if (!kind(entry, "type").equals("alternatives")) {
            return entry;
        }
        for (JsonElement child : array(entry, "children")) {
            JsonObject first = chosen(child.getAsJsonObject(), context);
            if (first != null) {
                return first;
            }
        }
        return null;
    }

    private static void give(JsonObject entry, Context context, List<ItemStack> output) {
        switch (kind(entry, "type")) {
            case "item" -> add(output, change(Flat.item(entry.get("name").getAsString()), entry, context));
            case "loot_table" -> {
                List<ItemStack> given = new ArrayList<>();
                table(new ResourceLocation(entry.get("name").getAsString()), context, given);
                given.forEach(stack -> add(output, change(stack, entry, context)));
            }
            case "onetwentyone:first_known_item" -> {
                for (JsonElement name : array(entry, "names")) {
                    ItemStack stack = Flat.item(name.getAsString());
                    if (!stack.isEmpty()) {
                        add(output, change(stack, entry, context));
                        return;
                    }
                }
            }
            case "empty" -> {
            }
            default -> OneTwentyOneMod.LOGGER.warn("Unknown loot entry {}", entry);
        }
    }

    // --- numbers ------------------------------------------------------------------------------------------------

    private static float decimal(JsonElement value, Random random) {
        if (value.isJsonPrimitive()) {
            return value.getAsFloat();
        }
        JsonObject range = value.getAsJsonObject();
        return MathHelper.nextFloat(random, range.get("min").getAsFloat(), range.get("max").getAsFloat());
    }

    private static int number(JsonElement value, Random random) {
        if (value.isJsonPrimitive()) {
            return Math.round(value.getAsFloat());
        }
        JsonObject range = value.getAsJsonObject();
        return MathHelper.getInt(random, MathHelper.floor(range.get("min").getAsFloat()), MathHelper.floor(range.get("max").getAsFloat()));
    }

    // --- conditions ---------------------------------------------------------------------------------------------

    private static boolean test(JsonObject holder, Context context) {
        for (JsonElement condition : array(holder, "conditions")) {
            if (!condition(condition.getAsJsonObject(), context)) {
                return false;
            }
        }
        return true;
    }

    private static boolean condition(JsonObject condition, Context context) {
        return switch (kind(condition, "condition")) {
            // The game itself throws a part of the drops away after an explosion.
            case "survives_explosion" -> true;
            case "killed_by_player" -> context.killedByPlayer;
            case "random_chance" -> context.random.nextFloat() < condition.get("chance").getAsFloat();
            case "random_chance_with_looting" -> context.random.nextFloat()
                    < condition.get("chance").getAsFloat() + context.looting * condition.get("looting_multiplier").getAsFloat();
            case "inverted" -> !condition(condition.getAsJsonObject("term"), context);
            case "block_state_property" -> context.state != null && matches(context.state, condition);
            case "match_tool" -> tool(condition.getAsJsonObject("predicate"), context.tool);
            case "table_bonus" -> {
                JsonArray chances = condition.getAsJsonArray("chances");
                yield context.random.nextFloat() < chances.get(Math.min(chances.size() - 1, fortune(context))).getAsFloat();
            }
            case "entity_properties" -> context.entity != null && entity(condition.getAsJsonObject("predicate"), context.entity);
            // Only the ghast has one: its own fireball sent back.
            case "damage_source_properties" -> context.source != null && context.source.getImmediateSource() instanceof EntityLargeFireball;
            default -> {
                OneTwentyOneMod.LOGGER.warn("Unknown loot condition {}", condition);
                yield false;
            }
        };
    }

    private static int fortune(Context context) {
        return EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, context.tool);
    }

    private static boolean matches(IBlockState state, JsonObject condition) {
        if (!new ResourceLocation(condition.get("block").getAsString()).equals(state.getBlock().getRegistryName())) {
            return false;
        }
        for (Map.Entry<String, JsonElement> wanted : condition.getAsJsonObject("properties").entrySet()) {
            IProperty<?> property = state.getBlock().getBlockState().getProperty(wanted.getKey());
            if (property == null || !valueName(state, property).equals(wanted.getValue().getAsString())) {
                return false;
            }
        }
        return true;
    }

    private static <T extends Comparable<T>> String valueName(IBlockState state, IProperty<T> property) {
        return property.getName(state.getValue(property));
    }

    private static boolean tool(JsonObject predicate, ItemStack tool) {
        if (predicate.has("enchantments")) {
            return EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0;
        }
        return tool.getItem() == Items.SHEARS;
    }

    private static boolean entity(JsonObject predicate, Entity entity) {
        if (predicate.has("flags") && !(entity instanceof EntityLivingBase living && living.isChild())) {
            return false;
        }
        Entity vehicle = entity.getRidingEntity();
        ResourceLocation type = vehicle == null ? null : EntityList.getKey(vehicle);
        // The zombie horse that can be ridden is one of this mod.
        return type != null && new ResourceLocation(predicate.getAsJsonObject("vehicle").get("type").getAsString()).getPath().equals(type.getPath());
    }

    // --- functions ----------------------------------------------------------------------------------------------

    private static ItemStack change(ItemStack given, JsonObject holder, Context context) {
        ItemStack stack = given;
        for (JsonElement element : array(holder, "functions")) {
            JsonObject function = element.getAsJsonObject();
            if (!stack.isEmpty() && test(function, context)) {
                stack = function(stack, function, context);
            }
        }
        return stack;
    }

    private static ItemStack function(ItemStack stack, JsonObject function, Context context) {
        Random random = context.random;
        switch (kind(function, "function")) {
            case "set_count" -> {
                int count = number(function.get("count"), random);
                stack.setCount(function.has("add") && function.get("add").getAsBoolean() ? stack.getCount() + count : count);
            }
            case "looting_enchant" -> {
                stack.grow(Math.round(context.looting * decimal(function.get("count"), random)));
                if (Gen.getInt(function, "limit", 0) > 0) {
                    stack.setCount(Math.min(stack.getCount(), function.get("limit").getAsInt()));
                }
            }
            case "limit_count" -> stack.setCount(Math.min(stack.getCount(), function.getAsJsonObject("limit").get("max").getAsInt()));
            case "apply_bonus" -> stack.grow(random.nextInt(function.getAsJsonObject("parameters").get("bonusMultiplier").getAsInt() * fortune(context) + 1));
            case "explosion_decay" -> {
            }
            case "set_damage" -> stack.setItemDamage(MathHelper.floor((1.0F - decimal(function.get("damage"), random)) * stack.getMaxDamage()));
            case "set_nbt" -> setTag(stack, function.get("tag").getAsString());
            case "set_potion" -> {
                PotionType type = PotionType.getPotionTypeForName(function.get("id").getAsString());
                PotionUtils.addPotionToItemStack(stack, type);
            }
            case "copy_name" -> {
                if (context.named != null && context.named.hasCustomName()) {
                    stack.setStackDisplayName(context.named.getName());
                }
            }
            case "copy_state" -> copyState(stack, function, context.state);
            case "enchant_with_levels" -> {
                return EnchantmentHelper.addRandomEnchantment(random, stack, number(function.get("levels"), random), function.get("treasure").getAsBoolean());
            }
            case "enchant_randomly" -> {
                return enchant(stack, function, random);
            }
            default -> OneTwentyOneMod.LOGGER.warn("Unknown loot function {}", function);
        }
        return stack;
    }

    private static void copyState(ItemStack stack, JsonObject function, @Nullable IBlockState state) {
        if (state == null) {
            return;
        }
        NBTTagCompound kept = stack.getOrCreateSubCompound("BlockStateTag");
        for (JsonElement name : array(function, "properties")) {
            IProperty<?> property = state.getBlock().getBlockState().getProperty(name.getAsString());
            if (property != null) {
                kept.setString(property.getName(), valueName(state, property));
            }
        }
    }

    private static ItemStack enchant(ItemStack stack, JsonObject function, Random random) {
        boolean book = stack.getItem() == Items.BOOK;
        List<Enchantment> choices = function.has("enchantments") ? names(function.getAsJsonArray("enchantments")) : ForgeRegistries.ENCHANTMENTS.getValuesCollection().stream()
                .filter(enchantment -> book ? enchantment.isAllowedOnBooks() : enchantment.canApply(stack)).collect(Collectors.toList());
        if (choices.isEmpty()) {
            return stack;
        }
        Enchantment chosen = choices.get(random.nextInt(choices.size()));
        int level = MathHelper.getInt(random, chosen.getMinLevel(), chosen.getMaxLevel());
        if (book) {
            ItemStack enchanted = new ItemStack(Items.ENCHANTED_BOOK);
            ItemEnchantedBook.addEnchantment(enchanted, new EnchantmentData(chosen, level));
            return enchanted;
        }
        stack.addEnchantment(chosen, level);
        return stack;
    }

    private static List<Enchantment> names(JsonArray names) {
        List<Enchantment> known = new ArrayList<>();
        names.forEach(name -> {
            Enchantment enchantment = enchantment(name.getAsString());
            if (enchantment != null) {
                known.add(enchantment);
            }
        });
        return known;
    }

    /** Null for the enchantments that this game does not have. */
    @Nullable
    public static Enchantment enchantment(String name) {
        ResourceLocation id = new ResourceLocation(name);
        return ForgeRegistries.ENCHANTMENTS.containsKey(id) ? ForgeRegistries.ENCHANTMENTS.getValue(id) : null;
    }

    /** Adds the tag, with the enchantments by number as this version wants them. */
    private static void setTag(ItemStack stack, String text) {
        try {
            NBTTagCompound tag = JsonToNBT.getTagFromJson(text);
            if (tag.hasKey("Enchantments")) {
                tag.setTag("ench", numbers(tag.getTagList("Enchantments", 10)));
                tag.removeTag("Enchantments");
            }
            if (tag.hasKey("StoredEnchantments")) {
                tag.setTag("StoredEnchantments", numbers(tag.getTagList("StoredEnchantments", 10)));
            }
            NBTTagCompound now = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
            now.merge(tag);
            stack.setTagCompound(now);
        } catch (NBTException e) {
            OneTwentyOneMod.LOGGER.warn("Bad tag in a loot table: {}", text, e);
        }
    }

    private static NBTTagList numbers(NBTTagList named) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < named.tagCount(); i++) {
            Enchantment enchantment = enchantment(named.getCompoundTagAt(i).getString("id"));
            if (enchantment != null) {
                NBTTagCompound one = new NBTTagCompound();
                one.setShort("id", (short) Enchantment.getEnchantmentID(enchantment));
                one.setShort("lvl", named.getCompoundTagAt(i).getShort("lvl"));
                list.appendTag(one);
            }
        }
        return list;
    }

    // --- tables of the game ---------------------------------------------------------------------------------------

    /** A table of this mod under the class of the game, for the chests and the commands. */
    public static final class Table extends LootTable {
        private final ResourceLocation id;

        public Table(ResourceLocation id) {
            super(new LootPool[0]);
            this.id = id;
        }

        @Override
        public List<ItemStack> generateLootForPools(Random random, LootContext context) {
            Context own = new Context(random);
            own.luck = context.getLuck();
            own.entity = context.getLootedEntity();
            own.killedByPlayer = context.getKillerPlayer() != null;
            own.looting = context.getLootingModifier();
            return exists(this.id) ? roll(this.id, own) : Collections.emptyList();
        }
    }
}
