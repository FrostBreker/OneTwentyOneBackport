package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.mixin.ItemAccessor;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.ITag;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.RegistryObject;

import javax.annotation.Nullable;

public final class ModCreativeTabs {
    /** Items that belong on the tab, with the feature and the tag they depend on. */
    public interface Shelf {
        void accept(IItemProvider item, String feature, @Nullable ITag.INamedTag<Item> needed);

        default void accept(IItemProvider item, String feature) {
            this.accept(item, feature, null);
        }
    }

    public static final ItemGroup ONE_TWENTY_ONE_TAB = new ItemGroup("onetwentyone") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.MACE.get());
        }

        @Override
        public void fillItemList(NonNullList<ItemStack> list) {
            fill((item, feature, needed) -> {
                if (needed == null ? BackportCapabilities.isFeatureEnabled(feature) : CreativeVisibilityHelper.isAvailable(feature, needed)) {
                    list.add(new ItemStack(item));
                }
            });
        }
    };

    /** The search only finds the items that have a tab of their own. */
    public static void setup() {
        fill((item, feature, needed) -> {
            if (BackportCapabilities.isFeatureEnabled(feature)) {
                ((ItemAccessor) item.asItem()).setCategory(ONE_TWENTY_ONE_TAB);
            }
        });
    }

    private static void fill(Shelf shelf) {
            // Combat & Trial Chambers
            shelf.accept(ModItems.MACE.get(), "onetwentyone:mace");
            shelf.accept(ModBlocks.HEAVY_CORE.get(), "onetwentyone:mace");
            shelf.accept(ModItems.BREEZE_ROD.get(), "onetwentyone:breeze");
            shelf.accept(ModItems.WIND_CHARGE.get(), "onetwentyone:wind_charge");
            shelf.accept(ModItems.TRIAL_KEY.get(), "onetwentyone:trial_chambers");
            shelf.accept(ModItems.OMINOUS_TRIAL_KEY.get(), "onetwentyone:trial_chambers");
            shelf.accept(ModItems.OMINOUS_BOTTLE.get(), "onetwentyone:trial_chambers");
            shelf.accept(ModBlocks.TRIAL_SPAWNER.get(), "onetwentyone:trial_chambers");
            shelf.accept(ModBlocks.VAULT.get(), "onetwentyone:trial_chambers");

            // Crafter
            shelf.accept(ModBlocks.CRAFTER.get(), "onetwentyone:crafter");

            // Armadillo & Wolf Armor
            shelf.accept(ModItems.ARMADILLO_SCUTE.get(), "onetwentyone:armadillo");
            shelf.accept(ModItems.WOLF_ARMOR.get(), "onetwentyone:armadillo");

            // Trims, Sherds, Music Discs
            shelf.accept(ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE.get(), "onetwentyone:trims");
            shelf.accept(ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE.get(), "onetwentyone:trims");
            shelf.accept(ModItems.FLOW_BANNER_PATTERN.get(), "onetwentyone:trial_chambers");
            shelf.accept(ModItems.GUSTER_BANNER_PATTERN.get(), "onetwentyone:trial_chambers");
            shelf.accept(ModItems.FLOW_POTTERY_SHERD.get(), "onetwentyone:sherds");
            shelf.accept(ModItems.GUSTER_POTTERY_SHERD.get(), "onetwentyone:sherds");
            shelf.accept(ModItems.SCRAPE_POTTERY_SHERD.get(), "onetwentyone:sherds");
            shelf.accept(ModItems.MUSIC_DISC_CREATOR.get(), "onetwentyone:music_discs");
            shelf.accept(ModItems.MUSIC_DISC_CREATOR_MUSIC_BOX.get(), "onetwentyone:music_discs");
            shelf.accept(ModItems.MUSIC_DISC_PRECIPICE.get(), "onetwentyone:music_discs");

            // Spawn Eggs
            shelf.accept(ModItems.BREEZE_SPAWN_EGG.get(), "onetwentyone:breeze");
            shelf.accept(ModItems.BOGGED_SPAWN_EGG.get(), "onetwentyone:bogged");
            shelf.accept(ModItems.ARMADILLO_SPAWN_EGG.get(), "onetwentyone:armadillo");

            // Tuff family (tag-gated via FrostBackportLib for cross-version safety)
            shelf.accept(ModBlocks.TUFF_STAIRS.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.TUFF_SLAB.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.TUFF_WALL.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.CHISELED_TUFF.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.POLISHED_TUFF.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.POLISHED_TUFF_STAIRS.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.POLISHED_TUFF_SLAB.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.POLISHED_TUFF_WALL.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.TUFF_BRICKS.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.TUFF_BRICK_STAIRS.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.TUFF_BRICK_SLAB.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.TUFF_BRICK_WALL.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
            shelf.accept(ModBlocks.CHISELED_TUFF_BRICKS.get(), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);

            // Copper family (unwaxed + waxed)
            for (var blockObj : new RegistryObject[]{
                    ModBlocks.COPPER_BULB, ModBlocks.EXPOSED_COPPER_BULB, ModBlocks.WEATHERED_COPPER_BULB, ModBlocks.OXIDIZED_COPPER_BULB,
                    ModBlocks.WAXED_COPPER_BULB, ModBlocks.WAXED_EXPOSED_COPPER_BULB, ModBlocks.WAXED_WEATHERED_COPPER_BULB, ModBlocks.WAXED_OXIDIZED_COPPER_BULB,
                    ModBlocks.COPPER_GRATE, ModBlocks.EXPOSED_COPPER_GRATE, ModBlocks.WEATHERED_COPPER_GRATE, ModBlocks.OXIDIZED_COPPER_GRATE,
                    ModBlocks.WAXED_COPPER_GRATE, ModBlocks.WAXED_EXPOSED_COPPER_GRATE, ModBlocks.WAXED_WEATHERED_COPPER_GRATE, ModBlocks.WAXED_OXIDIZED_COPPER_GRATE,
                    ModBlocks.CHISELED_COPPER, ModBlocks.EXPOSED_CHISELED_COPPER, ModBlocks.WEATHERED_CHISELED_COPPER, ModBlocks.OXIDIZED_CHISELED_COPPER,
                    ModBlocks.WAXED_CHISELED_COPPER, ModBlocks.WAXED_EXPOSED_CHISELED_COPPER, ModBlocks.WAXED_WEATHERED_CHISELED_COPPER, ModBlocks.WAXED_OXIDIZED_CHISELED_COPPER,
                    ModBlocks.COPPER_DOOR, ModBlocks.EXPOSED_COPPER_DOOR, ModBlocks.WEATHERED_COPPER_DOOR, ModBlocks.OXIDIZED_COPPER_DOOR,
                    ModBlocks.WAXED_COPPER_DOOR, ModBlocks.WAXED_EXPOSED_COPPER_DOOR, ModBlocks.WAXED_WEATHERED_COPPER_DOOR, ModBlocks.WAXED_OXIDIZED_COPPER_DOOR,
                    ModBlocks.COPPER_TRAPDOOR, ModBlocks.EXPOSED_COPPER_TRAPDOOR, ModBlocks.WEATHERED_COPPER_TRAPDOOR, ModBlocks.OXIDIZED_COPPER_TRAPDOOR,
                    ModBlocks.WAXED_COPPER_TRAPDOOR, ModBlocks.WAXED_EXPOSED_COPPER_TRAPDOOR, ModBlocks.WAXED_WEATHERED_COPPER_TRAPDOOR, ModBlocks.WAXED_OXIDIZED_COPPER_TRAPDOOR
            }) {
                shelf.accept((IItemProvider) blockObj.get(),
                        "onetwentyone:copper_blocks", BackportTags.Items.COPPER_INGOTS);
            }
            for (IItemProvider item : PaleGarden.creativeItems()) {
                shelf.accept(item, PaleGarden.FEATURE);
            }
            for (IItemProvider item : SpringToLife.creativeItems()) {
                shelf.accept(item, SpringToLife.FEATURE);
            }
            for (IItemProvider item : ChaseTheSkies.creativeItems()) {
                shelf.accept(item, ChaseTheSkies.FEATURE);
            }
            Bundles.fillTab(shelf);
            for (IItemProvider item : MountsOfMayhem.creativeItems()) {
                shelf.accept(item, MountsOfMayhem.FEATURE);
            }
            for (IItemProvider item : CopperAge.creativeItems()) {
                shelf.accept(item, CopperAge.FEATURE);
            }
    }

    private ModCreativeTabs() {
    }
}
