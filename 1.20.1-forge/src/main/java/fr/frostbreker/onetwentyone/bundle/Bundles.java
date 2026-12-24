package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The bundles and the two banner patterns of 1.21.2. */
public final class Bundles {
    public static final String FEATURE = "onetwentyone:bundles_of_bravery";
    private static final List<DyeColor> ORDER = List.of(DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK, DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
            DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<RecipeSerializer<DyeingRecipe>> DYEING = SERIALIZERS.register("crafting_transmute", DyeingRecipe.Serializer::new);
    public static final Map<DyeColor, RegistryObject<Item>> DYED = new EnumMap<>(DyeColor.class);
    public static final RegistryObject<Item> FIELD_MASONED_BANNER_PATTERN = pattern("field_masoned");
    public static final RegistryObject<Item> BORDURE_INDENTED_BANNER_PATTERN = pattern("bordure_indented");

    static {
        for (DyeColor color : ORDER) {
            DYED.put(color, ModItems.ITEMS.register(color.getName() + "_bundle", () -> new BundleItem(new Item.Properties().stacksTo(1))));
        }
    }

    private Bundles() {
    }

    private static RegistryObject<Item> pattern(String name) {
        return ModItems.ITEMS.register(name + "_banner_pattern", () -> new BannerPatternItem(
                TagKey.create(Registries.BANNER_PATTERN, OneTwentyOneMod.id("pattern_item/" + name)), new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    }

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        BackportCapabilities.registerFeature(FEATURE);
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    public static void fillTab(CreativeModeTab.Output output) {
        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, Items.BUNDLE, FEATURE);
        ORDER.forEach(color -> CreativeVisibilityHelper.acceptIfFeatureEnabled(output, DYED.get(color).get(), FEATURE));
        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, FIELD_MASONED_BANNER_PATTERN.get(), FEATURE);
        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, BORDURE_INDENTED_BANNER_PATTERN.get(), FEATURE);
    }

    /** The models of an open bundle, drawn behind and before the chosen item. */
    public static ResourceLocation openModel(Item bundle, boolean back) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(bundle);
        return OneTwentyOneMod.id("item/" + (id == null ? "bundle" : id.getPath()) + (back ? "_open_back" : "_open_front"));
    }
}
