package fr.frostbreker.onetwentyone.trade;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** The wandering trader of 1.21.5: it buys two things, and it sells two special and five common ones. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class WanderingTrades {
    public static final int BOUGHT = 2;
    public static final int SPECIAL = 2;
    public static final int COMMON = 5;
    private static final float PRICE_CHANGE = 0.05F;
    /** Item, price in emeralds, count and uses. */
    private static final String[] SPECIAL_GOODS = {
            "packed_ice 1 1 6", "blue_ice 6 1 6", "gunpowder 1 4 2", "podzol 3 3 6", "acacia_log 1 8 4", "birch_log 1 8 4", "dark_oak_log 1 8 4",
            "jungle_log 1 8 4", "oak_log 1 8 4", "spruce_log 1 8 4", "cherry_log 1 8 4", "mangrove_log 1 8 4", "onetwentyone:pale_oak_log 1 8 4"
    };
    private static final String[] COMMON_GOODS = {
            "tropical_fish_bucket 3 1 4", "pufferfish_bucket 3 1 4", "sea_pickle 2 1 5", "slime_ball 4 1 5", "glowstone 2 1 5", "nautilus_shell 5 1 5",
            "fern 1 1 12", "sugar_cane 1 1 8", "pumpkin 1 1 4", "kelp 3 1 12", "cactus 3 1 8", "dandelion 1 1 12", "poppy 1 1 12", "blue_orchid 1 1 8",
            "allium 1 1 12", "azure_bluet 1 1 12", "red_tulip 1 1 12", "orange_tulip 1 1 12", "white_tulip 1 1 12", "pink_tulip 1 1 12", "oxeye_daisy 1 1 12",
            "cornflower 1 1 12", "lily_of_the_valley 1 1 7", "onetwentyone:open_eyeblossom 1 1 7", "wheat_seeds 1 1 12", "beetroot_seeds 1 1 12",
            "pumpkin_seeds 1 1 12", "melon_seeds 1 1 12", "acacia_sapling 5 1 8", "birch_sapling 5 1 8", "dark_oak_sapling 5 1 8", "jungle_sapling 5 1 8",
            "oak_sapling 5 1 8", "spruce_sapling 5 1 8", "cherry_sapling 5 1 8", "onetwentyone:pale_oak_sapling 5 1 8", "mangrove_propagule 5 1 8",
            "red_dye 1 3 12", "white_dye 1 3 12", "blue_dye 1 3 12", "pink_dye 1 3 12", "black_dye 1 3 12", "green_dye 1 3 12", "light_gray_dye 1 3 12",
            "magenta_dye 1 3 12", "yellow_dye 1 3 12", "gray_dye 1 3 12", "purple_dye 1 3 12", "light_blue_dye 1 3 12", "lime_dye 1 3 12", "orange_dye 1 3 12",
            "brown_dye 1 3 12", "cyan_dye 1 3 12", "brain_coral_block 3 1 8", "bubble_coral_block 3 1 8", "fire_coral_block 3 1 8", "horn_coral_block 3 1 8",
            "tube_coral_block 3 1 8", "vine 1 3 4", "onetwentyone:pale_hanging_moss 1 3 4", "brown_mushroom 1 3 4", "red_mushroom 1 3 4", "lily_pad 1 5 2",
            "small_dripleaf 1 2 5", "sand 1 8 8", "red_sand 1 4 6", "pointed_dripstone 1 2 5", "rooted_dirt 1 2 5", "moss_block 1 2 5",
            "onetwentyone:pale_moss_block 1 2 5", "onetwentyone:wildflowers 1 1 12", "onetwentyone:tall_dry_grass 1 1 12", "onetwentyone:firefly_bush 3 1 12"
    };
    public static final ItemListing[] PURCHASES = {
            buy(PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER), 1),
            buy(new ItemStack(Items.WATER_BUCKET), 2),
            buy(new ItemStack(Items.MILK_BUCKET), 2),
            buy(new ItemStack(Items.FERMENTED_SPIDER_EYE), 3),
            buy(new ItemStack(Items.BAKED_POTATO, 4), 1),
            buy(new ItemStack(Items.HAY_BLOCK), 1)
    };

    private WanderingTrades() {
    }

    /** First of all listeners, so that the trades of other mods are kept. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTrades(WandererTradesEvent event) {
        if (SpringToLife.isEnabled()) {
            replace(event.getGenericTrades(), COMMON_GOODS);
            replace(event.getRareTrades(), SPECIAL_GOODS);
            event.getRareTrades().add((trader, random) -> {
                int level = 5 + random.nextInt(15);
                return offer(new ItemStack(Items.EMERALD, 1 + level), EnchantmentHelper.enchantItem(random, new ItemStack(Items.IRON_PICKAXE), level, false), 1, 0.2F);
            });
            event.getRareTrades().add((trader, random) -> offer(new ItemStack(Items.EMERALD, 5),
                    PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.LONG_INVISIBILITY), 1, PRICE_CHANGE));
        }
    }

    private static void replace(List<ItemListing> trades, String[] goods) {
        trades.clear();
        for (String line : goods) {
            String[] parts = line.split(" ");
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(parts[0]));
            int emeralds = Integer.parseInt(parts[1]);
            int count = Integer.parseInt(parts[2]);
            int uses = Integer.parseInt(parts[3]);
            trades.add((trader, random) -> offer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(item, count), uses, PRICE_CHANGE));
        }
    }

    private static ItemListing buy(ItemStack wanted, int emeralds) {
        return (trader, random) -> offer(wanted.copy(), new ItemStack(Items.EMERALD, emeralds), 2, PRICE_CHANGE);
    }

    private static MerchantOffer offer(ItemStack price, ItemStack goods, int uses, float priceChange) {
        return new MerchantOffer(price, goods, uses, 1, priceChange);
    }
}
