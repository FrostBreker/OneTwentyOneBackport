package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.init.ModCreativeTabs;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.tileentity.BannerPattern;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The bundles and the two banner patterns of 1.21.2. */
public final class Bundles {
    public static final String FEATURE = "onetwentyone:bundles_of_bravery";
    private static final List<EnumDyeColor> ORDER = J8.listOf(EnumDyeColor.WHITE, EnumDyeColor.SILVER, EnumDyeColor.GRAY, EnumDyeColor.BLACK, EnumDyeColor.BROWN, EnumDyeColor.RED, EnumDyeColor.ORANGE, EnumDyeColor.YELLOW,
            EnumDyeColor.LIME, EnumDyeColor.GREEN, EnumDyeColor.CYAN, EnumDyeColor.LIGHT_BLUE, EnumDyeColor.BLUE, EnumDyeColor.PURPLE, EnumDyeColor.MAGENTA, EnumDyeColor.PINK);
    public static final Map<EnumDyeColor, RegistryObject<Item>> DYED = new EnumMap<>(EnumDyeColor.class);
    public static final RegistryObject<Item> FIELD_MASONED_BANNER_PATTERN = pattern("field_masoned", BannerPattern.BRICKS);
    public static final RegistryObject<Item> BORDURE_INDENTED_BANNER_PATTERN = pattern("bordure_indented", BannerPattern.CURLY_BORDER);

    /** The plain bundle. The one of Caves and Cliffs Backport turns into it. */
    public static final RegistryObject<Item> BUNDLE = ModItems.ITEMS.register("bundle", () -> new BundleItem(new ItemProps().stacksTo(1)));

    static {
        for (EnumDyeColor color : ORDER) {
            DYED.put(color, ModItems.ITEMS.register(Later.nameOf(color) + "_bundle", () -> new BundleItem(new ItemProps().stacksTo(1))));
        }
    }

    private Bundles() {
    }

    private static RegistryObject<Item> pattern(String name, BannerPattern pattern) {
        return ModItems.ITEMS.register(name + "_banner_pattern", () -> new BannerPatternItem(pattern, new ItemProps().stacksTo(1).rarity(EnumRarity.UNCOMMON)));
    }

    /** Called before the first item is made. */
    public static void register() {
        BackportCapabilities.registerFeature(FEATURE);
    }

    /** The recipes that data files cannot describe. */
    public static void addRecipes(IForgeRegistry<IRecipe> recipes) {
        recipes.register(new BannerPatternRecipe().setRegistryName(OneTwentyOneMod.id("banner_pattern")));
        DYED.forEach((color, bundle) -> recipes.register(new DyeingRecipe(color, bundle.get()).setRegistryName(OneTwentyOneMod.id("dyeing_" + Later.nameOf(color) + "_bundle"))));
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
        ResourceLocation id = bundle.getRegistryName();
        return OneTwentyOneMod.id((id == null ? "bundle" : id.getPath()) + (back ? "_open_back" : "_open_front"));
    }
}
