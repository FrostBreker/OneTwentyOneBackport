package fr.frostbreker.onetwentyone.trade;

import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.map.ExplorerMaps;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBanner;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeMesa;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.MapDecoration;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.VillagerRegistry;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/** Since 1.21.5 a cartographer sells maps to the places and banners that suit its home. Villagers have no looks of their own here, so the home is the biome around. */
public final class CartographerTrades {
    private static final int USES = 12;
    private static final int CAREER = 1;
    private static final int OFFERS = 2;

    private enum Home {
        DESERT, JUNGLE, PLAINS, SAVANNA, SNOW, SWAMP, TAIGA;

        private static Home of(Entity trader) {
            Biome biome = trader.world.getBiome(trader.getPosition());
            if (biome instanceof BiomeMesa) {
                return DESERT;
            } else if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SNOWY)) {
                return SNOW;
            } else if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.JUNGLE)) {
                return JUNGLE;
            } else if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SWAMP)) {
                return SWAMP;
            } else if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SAVANNA)) {
                return SAVANNA;
            } else if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.CONIFEROUS)) {
                return TAIGA;
            }
            return BiomeDictionary.hasType(biome, BiomeDictionary.Type.SANDY) || BiomeDictionary.hasType(biome, BiomeDictionary.Type.MESA) ? DESERT : PLAINS;
        }
    }

    /** One possible offer, null when the villager cannot make it. */
    private interface Trade {
        @Nullable
        MerchantRecipe offer(Entity trader);
    }

    private CartographerTrades() {
    }

    /** The lists of the game stay for the time when the feature is switched off. */
    public static void setup() {
        VillagerRegistry.VillagerProfession librarian = ForgeRegistries.VILLAGER_PROFESSIONS.getValue(new ResourceLocation("librarian"));
        if (librarian == null) {
            return;
        }
        VillagerRegistry.VillagerCareer career = librarian.getCareer(CAREER);
        List<List<EntityVillager.ITradeList>> usual = ObfuscationReflectionHelper.getPrivateValue(VillagerRegistry.VillagerCareer.class, career, "trades");
        List<List<Trade>> levels = levels();
        for (int i = 0; i < levels.size(); i++) {
            while (usual.size() <= i) {
                usual.add(new ArrayList<>());
            }
            List<EntityVillager.ITradeList> before = new ArrayList<>(usual.get(i));
            List<Trade> trades = levels.get(i);
            boolean isMapLevel = i == 2;
            usual.set(i, new ArrayList<>(Collections.singletonList((merchant, recipes, random) -> {
                if (SpringToLife.isEnabled()) {
                    pick(trades, (Entity) merchant, recipes, random);
                    return;
                }
                before.forEach(trade -> trade.addMerchantRecipe(merchant, recipes, random));
                if (isMapLevel) {
                    add(ExplorerMaps.TRIAL_CHAMBERS.offer((Entity) merchant, 12), recipes);
                }
            })));
        }
    }

    private static boolean add(@Nullable MerchantRecipe offer, MerchantRecipeList recipes) {
        return offer != null && recipes.add(offer);
    }

    /** Two offers of the level by chance. */
    private static void pick(List<Trade> trades, Entity trader, MerchantRecipeList recipes, Random random) {
        List<Trade> left = new ArrayList<>(trades);
        int made = 0;
        while (made < OFFERS && !left.isEmpty()) {
            if (add(left.remove(random.nextInt(left.size())).offer(trader), recipes)) {
                made++;
            }
        }
    }

    private static List<List<Trade>> levels() {
        List<Trade> novice = J8.listOf(buy(Items.PAPER, 24), sell(new ItemStack(Items.MAP), 7));
        List<Trade> apprentice = J8.listOf(buy(Item.getItemFromBlock(Blocks.GLASS_PANE), 11),
                only(map(ExplorerMaps.VILLAGE_TAIGA), Home.SWAMP, Home.SNOW, Home.PLAINS),
                only(map(ExplorerMaps.EXPLORER_SWAMP), Home.TAIGA, Home.SNOW, Home.JUNGLE),
                only(map(ExplorerMaps.VILLAGE_SNOWY), Home.TAIGA, Home.SWAMP),
                only(map(ExplorerMaps.VILLAGE_SAVANNA), Home.PLAINS, Home.JUNGLE, Home.DESERT),
                only(map(ExplorerMaps.VILLAGE_PLAINS), Home.TAIGA, Home.SNOW, Home.SAVANNA, Home.DESERT),
                only(map(ExplorerMaps.EXPLORER_JUNGLE), Home.SWAMP, Home.SAVANNA, Home.DESERT),
                only(map(ExplorerMaps.VILLAGE_DESERT), Home.SAVANNA, Home.JUNGLE));
        List<Trade> journeyman = J8.listOf(buy(Items.COMPASS, 1), map(13, "Monument", MapDecoration.Type.MONUMENT),
                trader -> ExplorerMaps.TRIAL_CHAMBERS.offer(trader, 12));
        List<Trade> expert = new ArrayList<>();
        expert.add(sell(new ItemStack(Items.ITEM_FRAME), 7));
        banner(expert, EnumDyeColor.BLUE, Home.SNOW, Home.TAIGA);
        banner(expert, EnumDyeColor.WHITE, Home.SNOW, Home.PLAINS);
        banner(expert, EnumDyeColor.RED, Home.SNOW, Home.SAVANNA);
        banner(expert, EnumDyeColor.GREEN, Home.DESERT, Home.SAVANNA, Home.JUNGLE);
        banner(expert, EnumDyeColor.LIME, Home.DESERT, Home.TAIGA);
        banner(expert, EnumDyeColor.PURPLE, Home.TAIGA, Home.SWAMP);
        banner(expert, EnumDyeColor.CYAN, Home.DESERT, Home.SNOW);
        banner(expert, EnumDyeColor.YELLOW, Home.PLAINS, Home.JUNGLE);
        banner(expert, EnumDyeColor.ORANGE, Home.SAVANNA, Home.DESERT);
        banner(expert, EnumDyeColor.BROWN, Home.PLAINS, Home.JUNGLE);
        banner(expert, EnumDyeColor.MAGENTA, Home.SAVANNA);
        banner(expert, EnumDyeColor.LIGHT_BLUE, Home.SNOW, Home.SWAMP);
        banner(expert, EnumDyeColor.PINK, Home.TAIGA, Home.PLAINS);
        banner(expert, EnumDyeColor.GRAY, Home.DESERT);
        banner(expert, EnumDyeColor.BLACK, Home.SWAMP);
        List<Trade> master = J8.listOf(map(14, "Mansion", MapDecoration.Type.MANSION));
        return J8.listOf(novice, apprentice, journeyman, expert, master);
    }

    private static void banner(List<Trade> trades, EnumDyeColor color, Home... homes) {
        trades.add(only(sell(ItemBanner.makeBanner(color, null), 2), homes));
    }

    private static Trade buy(Item item, int count) {
        return trader -> new MerchantRecipe(new ItemStack(item, count), ItemStack.EMPTY, new ItemStack(Items.EMERALD), 0, USES);
    }

    private static Trade sell(ItemStack goods, int emeralds) {
        return trader -> new MerchantRecipe(new ItemStack(Items.EMERALD, emeralds), ItemStack.EMPTY, goods.copy(), 0, USES);
    }

    private static Trade map(ExplorerMaps map) {
        return trader -> map.offer(trader, 8);
    }

    private static Trade only(Trade trade, Home... homes) {
        Set<Home> known = EnumSet.copyOf(Arrays.asList(homes));
        return trader -> known.contains(Home.of(trader)) ? trade.offer(trader) : null;
    }

    private static Trade map(int emeralds, String structure, MapDecoration.Type mark) {
        return trader -> {
            BlockPos place = trader.world.findNearestStructure(structure, trader.getPosition(), true);
            if (place == null) {
                return null;
            }
            ItemStack map = ItemMap.setupNewMap(trader.world, place.getX(), place.getZ(), (byte) 2, true, true);
            ItemMap.renderBiomePreviewMap(trader.world, map);
            MapData.addTargetDecoration(map, place, "+", mark);
            map.setTranslatableName("filled_map." + structure.toLowerCase(Locale.ROOT));
            return new MerchantRecipe(new ItemStack(Items.EMERALD, emeralds), new ItemStack(Items.COMPASS), map, 0, USES);
        };
    }
}
