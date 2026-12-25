package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.copper.CopperFamily;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nullable;

public final class ModCreativeTabs {
    /** Items that belong on the tab, with the feature and the ore dictionary name they depend on. */
    public interface Shelf {
        void accept(Object item, String feature, @Nullable String needed);

        default void accept(Object item, String feature) {
            this.accept(item, feature, null);
        }
    }

    public static final CreativeTabs MAIN = new CreativeTabs("onetwentyone") {
        @Override
        @SideOnly(Side.CLIENT)
        public ItemStack createIcon() {
            return new ItemStack(ModItems.MACE.get());
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void displayAllRelevantItems(NonNullList<ItemStack> list) {
            fill((item, feature, needed) -> {
                if (BackportCapabilities.isFeatureEnabled(feature) && (needed == null || OreDictionary.doesOreNameExist(needed))) {
                    list.add(item instanceof ItemStack stack ? stack : new ItemStack(C.asItem(item)));
                }
            });
        }
    };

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
        shelf.accept(ModBlocks.TUFF_STAIRS.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.TUFF_SLAB.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.TUFF_WALL.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.CHISELED_TUFF.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.POLISHED_TUFF.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.POLISHED_TUFF_STAIRS.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.POLISHED_TUFF_SLAB.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.POLISHED_TUFF_WALL.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.TUFF_BRICKS.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.TUFF_BRICK_STAIRS.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.TUFF_BRICK_SLAB.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.TUFF_BRICK_WALL.get(), "onetwentyone:tuff_blocks", "tuff");
        shelf.accept(ModBlocks.CHISELED_TUFF_BRICKS.get(), "onetwentyone:tuff_blocks", "tuff");

        for (CopperFamily family : ModBlocks.copperFamilies()) {
            for (Block block : family.all()) {
                shelf.accept(block, "onetwentyone:copper_blocks", "ingotCopper");
            }
        }
        for (Object item : PaleGarden.creativeItems()) {
            shelf.accept(item, PaleGarden.FEATURE);
        }
        for (Object item : SpringToLife.creativeItems()) {
            shelf.accept(item, SpringToLife.FEATURE);
        }
        for (Object item : ChaseTheSkies.creativeItems()) {
            shelf.accept(item, ChaseTheSkies.FEATURE);
        }
        Bundles.fillTab(shelf);
        for (Object item : MountsOfMayhem.creativeItems()) {
            shelf.accept(item, MountsOfMayhem.FEATURE);
        }
        for (Object item : CopperAge.creativeItems()) {
            shelf.accept(item, CopperAge.FEATURE);
        }
    }

    private ModCreativeTabs() {
    }
}
