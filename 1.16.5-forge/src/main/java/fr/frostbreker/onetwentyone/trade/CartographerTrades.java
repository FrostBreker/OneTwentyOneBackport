package fr.frostbreker.onetwentyone.trade;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.map.ExplorerMaps;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.merchant.villager.VillagerProfession;
import net.minecraft.entity.merchant.villager.VillagerTrades.ITrade;
import net.minecraft.entity.villager.VillagerType;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MerchantOffer;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.MapDecoration;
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

    private static void fill(List<ITrade> novice, List<ITrade> apprentice, List<ITrade> journeyman, List<ITrade> expert, List<ITrade> master) {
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
        journeyman.add(map(13, 10, Structure.OCEAN_MONUMENT, "filled_map.monument", MapDecoration.Type.MONUMENT));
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

        master.add(sell(Items.GLOBE_BANNER_PATTER, 8, 30));
        master.add(map(14, 30, Structure.WOODLAND_MANSION, "filled_map.mansion", MapDecoration.Type.MANSION));
    }

    private static void banner(List<ITrade> trades, Item banner, VillagerType... homes) {
        trades.add(only(sell(banner, 2, 15), homes));
    }

    private static ITrade buy(IItemProvider item, int count, int experience) {
        return (trader, random) -> new MerchantOffer(new ItemStack(item, count), new ItemStack(Items.EMERALD), USES, experience, 0.05F);
    }

    private static ITrade sell(IItemProvider item, int emeralds, int experience) {
        return (trader, random) -> new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(item), USES, experience, 0.05F);
    }

    private static ITrade only(ITrade trade, VillagerType... homes) {
        Set<VillagerType> types = J8.setOf(homes);
        return (trader, random) -> trader instanceof VillagerEntity villager && types.contains(villager.getVillagerData().getType()) ? trade.getOffer(trader, random) : null;
    }

    private static ITrade map(int emeralds, int experience, Structure<?> destination, String name, MapDecoration.Type mark) {
        return (trader, random) -> {
            if (!(trader.level instanceof ServerWorld level)) {
                return null;
            }
            BlockPos place = level.findNearestMapFeature(destination, trader.blockPosition(), 100, true);
            if (place == null) {
                return null;
            }
            ItemStack map = FilledMapItem.create(level, place.getX(), place.getZ(), (byte) 2, true, true);
            FilledMapItem.renderBiomePreviewMap(level, map);
            MapData.addTargetDecoration(map, place, "+", mark);
            map.setHoverName(new TranslationTextComponent(name));
            return new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(Items.COMPASS), map, USES, experience, 0.2F);
        };
    }
}
