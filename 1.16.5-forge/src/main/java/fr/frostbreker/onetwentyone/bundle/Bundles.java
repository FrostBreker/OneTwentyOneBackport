package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModCreativeTabs;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.item.BannerPatternItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.Rarity;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.tileentity.BannerPattern;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The bundles and the two banner patterns of 1.21.2. */
public final class Bundles {
    public static final String FEATURE = "onetwentyone:bundles_of_bravery";
    private static final List<DyeColor> ORDER = J8.listOf(DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK, DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
            DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK);
    private static final DeferredRegister<IRecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<IRecipeSerializer<DyeingRecipe>> DYEING = SERIALIZERS.register("crafting_transmute", DyeingRecipe.Serializer::new);
    public static final Map<DyeColor, RegistryObject<Item>> DYED = new EnumMap<>(DyeColor.class);
    public static final RegistryObject<Item> FIELD_MASONED_BANNER_PATTERN = pattern("field_masoned", BannerPattern.BRICKS);
    public static final RegistryObject<Item> BORDURE_INDENTED_BANNER_PATTERN = pattern("bordure_indented", BannerPattern.CURLY_BORDER);

    /** The plain bundle. The one of Caves and Cliffs Backport turns into it. */
    public static final RegistryObject<Item> BUNDLE = ModItems.ITEMS.register("bundle", () -> new BundleItem(new Item.Properties().stacksTo(1)));

    static {
        for (DyeColor color : ORDER) {
            DYED.put(color, ModItems.ITEMS.register(color.getName() + "_bundle", () -> new BundleItem(new Item.Properties().stacksTo(1))));
        }
    }

    private Bundles() {
    }

    private static RegistryObject<Item> pattern(String name, BannerPattern pattern) {
        return ModItems.ITEMS.register(name + "_banner_pattern", () -> new BannerPatternItem(pattern, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    }

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        BackportCapabilities.registerFeature(FEATURE);
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    public static void fillTab(ModCreativeTabs.Shelf shelf) {
        shelf.accept(BUNDLE.get(), FEATURE);
        ORDER.forEach(color -> shelf.accept(DYED.get(color).get(), FEATURE));
        shelf.accept(FIELD_MASONED_BANNER_PATTERN.get(), FEATURE);
        shelf.accept(BORDURE_INDENTED_BANNER_PATTERN.get(), FEATURE);
    }

    /** The models of an open bundle, drawn behind and before the chosen item. */
    public static ResourceLocation openModel(Item bundle, boolean back) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(bundle);
        return OneTwentyOneMod.id("item/" + (id == null ? "bundle" : id.getPath()) + (back ? "_open_back" : "_open_front"));
    }
}
