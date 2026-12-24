package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> ONE_TWENTY_ONE_TAB = TABS.register("onetwentyone_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.onetwentyone"))
                    .icon(() -> new ItemStack(ModItems.MACE.get()))
                    .displayItems((params, output) -> {
                        // Combat & Trial Chambers
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.MACE.get(), "onetwentyone:mace");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModBlocks.HEAVY_CORE.get(), "onetwentyone:mace");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.BREEZE_ROD.get(), "onetwentyone:breeze");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.WIND_CHARGE.get(), "onetwentyone:wind_charge");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.TRIAL_KEY.get(), "onetwentyone:trial_chambers");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.OMINOUS_TRIAL_KEY.get(), "onetwentyone:trial_chambers");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.OMINOUS_BOTTLE.get(), "onetwentyone:trial_chambers");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModBlocks.TRIAL_SPAWNER.get(), "onetwentyone:trial_chambers");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModBlocks.VAULT.get(), "onetwentyone:trial_chambers");

                        // Crafter
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModBlocks.CRAFTER.get(), "onetwentyone:crafter");

                        // Armadillo & Wolf Armor
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.ARMADILLO_SCUTE.get(), "onetwentyone:armadillo");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.WOLF_ARMOR.get(), "onetwentyone:armadillo");

                        // Trims, Sherds, Music Discs
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE.get(), "onetwentyone:trims");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE.get(), "onetwentyone:trims");
                        output.accept(ModItems.FLOW_BANNER_PATTERN.get());
                        output.accept(ModItems.GUSTER_BANNER_PATTERN.get());
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.FLOW_POTTERY_SHERD.get(), "onetwentyone:sherds");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.GUSTER_POTTERY_SHERD.get(), "onetwentyone:sherds");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.SCRAPE_POTTERY_SHERD.get(), "onetwentyone:sherds");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.MUSIC_DISC_CREATOR.get(), "onetwentyone:music_discs");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.MUSIC_DISC_CREATOR_MUSIC_BOX.get(), "onetwentyone:music_discs");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.MUSIC_DISC_PRECIPICE.get(), "onetwentyone:music_discs");

                        // Spawn Eggs
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.BREEZE_SPAWN_EGG.get(), "onetwentyone:breeze");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.BOGGED_SPAWN_EGG.get(), "onetwentyone:bogged");
                        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, ModItems.ARMADILLO_SPAWN_EGG.get(), "onetwentyone:armadillo");

                        // Tuff family (tag-gated via FrostBackportLib for cross-version safety)
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.TUFF_STAIRS.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.TUFF_SLAB.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.TUFF_WALL.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.CHISELED_TUFF.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.POLISHED_TUFF.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.POLISHED_TUFF_STAIRS.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.POLISHED_TUFF_SLAB.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.POLISHED_TUFF_WALL.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.TUFF_BRICKS.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.TUFF_BRICK_STAIRS.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.TUFF_BRICK_SLAB.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.TUFF_BRICK_WALL.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);
                        CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack(ModBlocks.CHISELED_TUFF_BRICKS.get()), "onetwentyone:tuff_blocks", BackportTags.Items.TUFF);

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
                            CreativeVisibilityHelper.acceptIfAvailable(output, new ItemStack((net.minecraft.world.level.ItemLike) blockObj.get()),
                                    "onetwentyone:copper_blocks", BackportTags.Items.COPPER_INGOTS);
                        }
                        for (ItemLike item : PaleGarden.creativeItems()) {
                            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, item.asItem(), PaleGarden.FEATURE);
                        }
                        for (ItemLike item : SpringToLife.creativeItems()) {
                            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, item.asItem(), SpringToLife.FEATURE);
                        }
                        for (ItemLike item : ChaseTheSkies.creativeItems()) {
                            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, item.asItem(), ChaseTheSkies.FEATURE);
                        }
                        Bundles.fillTab(output);
                        for (ItemLike item : MountsOfMayhem.creativeItems()) {
                            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, item.asItem(), MountsOfMayhem.FEATURE);
                        }
                        for (ItemLike item : CopperAge.creativeItems()) {
                            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, item.asItem(), CopperAge.FEATURE);
                        }
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
