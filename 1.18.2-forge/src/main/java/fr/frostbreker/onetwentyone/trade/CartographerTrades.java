package fr.frostbreker.onetwentyone.trade;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.map.ExplorerMaps;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ConfiguredStructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Set;

/** Since 1.21.5 a cartographer sells maps to the places and banners that suit its home. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class CartographerTrades {
    private static final int USES = 12;

    private CartographerTrades() {
    }

    /** First of all listeners, so that the trades of other mods are kept. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.CARTOGRAPHER) {
            return;
        }
        if (SpringToLife.isEnabled()) {
            event.getTrades().values().forEach(List::clear);
            fill(event.getTrades().get(1), event.getTrades().get(2), event.getTrades().get(3), event.getTrades().get(4), event.getTrades().get(5));
        } else {
            event.getTrades().get(3).add(ExplorerMaps.TRIAL_CHAMBERS.trade(12, 10));
        }
    }

    private static void fill(List<ItemListing> novice, List<ItemListing> apprentice, List<ItemListing> journeyman, List<ItemListing> expert, List<ItemListing> master) {
        novice.add(buy(Items.PAPER, 24, 2));
        novice.add(sell(Items.MAP, 7, 1));

        apprentice.add(buy(Items.GLASS_PANE, 11, 10));
        apprentice.add(only(ExplorerMaps.VILLAGE_TAIGA.trade(8, 5), VillagerType.SWAMP, VillagerType.SNOW, VillagerType.PLAINS));
        apprentice.add(only(ExplorerMaps.EXPLORER_SWAMP.trade(8, 5), VillagerType.TAIGA, VillagerType.SNOW, VillagerType.JUNGLE));
        apprentice.add(only(ExplorerMaps.VILLAGE_SNOWY.trade(8, 5), VillagerType.TAIGA, VillagerType.SWAMP));
        apprentice.add(only(ExplorerMaps.VILLAGE_SAVANNA.trade(8, 5), VillagerType.PLAINS, VillagerType.JUNGLE, VillagerType.DESERT));
        apprentice.add(only(ExplorerMaps.VILLAGE_PLAINS.trade(8, 5), VillagerType.TAIGA, VillagerType.SNOW, VillagerType.SAVANNA, VillagerType.DESERT));
        apprentice.add(only(ExplorerMaps.EXPLORER_JUNGLE.trade(8, 5), VillagerType.SWAMP, VillagerType.SAVANNA, VillagerType.DESERT));
        apprentice.add(only(ExplorerMaps.VILLAGE_DESERT.trade(8, 5), VillagerType.SAVANNA, VillagerType.JUNGLE));

        journeyman.add(buy(Items.COMPASS, 1, 20));
        journeyman.add(map(13, 10, ConfiguredStructureTags.ON_OCEAN_EXPLORER_MAPS, "filled_map.monument", MapDecoration.Type.MONUMENT));
        journeyman.add(ExplorerMaps.TRIAL_CHAMBERS.trade(12, 10));

        expert.add(sell(Items.ITEM_FRAME, 7, 15));
        banner(expert, Items.BLUE_BANNER, VillagerType.SNOW, VillagerType.TAIGA);
        banner(expert, Items.WHITE_BANNER, VillagerType.SNOW, VillagerType.PLAINS);
        banner(expert, Items.RED_BANNER, VillagerType.SNOW, VillagerType.SAVANNA);
        banner(expert, Items.GREEN_BANNER, VillagerType.DESERT, VillagerType.SAVANNA, VillagerType.JUNGLE);
        banner(expert, Items.LIME_BANNER, VillagerType.DESERT, VillagerType.TAIGA);
        banner(expert, Items.PURPLE_BANNER, VillagerType.TAIGA, VillagerType.SWAMP);
        banner(expert, Items.CYAN_BANNER, VillagerType.DESERT, VillagerType.SNOW);
        banner(expert, Items.YELLOW_BANNER, VillagerType.PLAINS, VillagerType.JUNGLE);
        banner(expert, Items.ORANGE_BANNER, VillagerType.SAVANNA, VillagerType.DESERT);
        banner(expert, Items.BROWN_BANNER, VillagerType.PLAINS, VillagerType.JUNGLE);
        banner(expert, Items.MAGENTA_BANNER, VillagerType.SAVANNA);
        banner(expert, Items.LIGHT_BLUE_BANNER, VillagerType.SNOW, VillagerType.SWAMP);
        banner(expert, Items.PINK_BANNER, VillagerType.TAIGA, VillagerType.PLAINS);
        banner(expert, Items.GRAY_BANNER, VillagerType.DESERT);
        banner(expert, Items.BLACK_BANNER, VillagerType.SWAMP);

        master.add(sell(Items.GLOBE_BANNER_PATTERN, 8, 30));
        master.add(map(14, 30, ConfiguredStructureTags.ON_WOODLAND_EXPLORER_MAPS, "filled_map.mansion", MapDecoration.Type.MANSION));
    }

    private static void banner(List<ItemListing> trades, Item banner, VillagerType... homes) {
        trades.add(only(sell(banner, 2, 15), homes));
    }

    private static ItemListing buy(ItemLike item, int count, int experience) {
        return (trader, random) -> new MerchantOffer(new ItemStack(item, count), new ItemStack(Items.EMERALD), USES, experience, 0.05F);
    }

    private static ItemListing sell(ItemLike item, int emeralds, int experience) {
        return (trader, random) -> new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(item), USES, experience, 0.05F);
    }

    private static ItemListing only(ItemListing trade, VillagerType... homes) {
        Set<VillagerType> types = Set.of(homes);
        return (trader, random) -> trader instanceof Villager villager && types.contains(villager.getVillagerData().getType()) ? trade.getOffer(trader, random) : null;
    }

    private static ItemListing map(int emeralds, int experience, TagKey<ConfiguredStructureFeature<?, ?>> destinations, String name, MapDecoration.Type mark) {
        return (trader, random) -> {
            if (!(trader.level instanceof ServerLevel level)) {
                return null;
            }
            BlockPos place = level.findNearestMapFeature(destinations, trader.blockPosition(), 100, true);
            if (place == null) {
                return null;
            }
            ItemStack map = MapItem.create(level, place.getX(), place.getZ(), (byte) 2, true, true);
            MapItem.renderBiomePreviewMap(level, map);
            MapItemSavedData.addTargetDecoration(map, place, "+", mark);
            map.setHoverName(new TranslatableComponent(name));
            return new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(Items.COMPASS), map, USES, experience, 0.2F);
        };
    }
}
