package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MaterialColor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/** The eight blocks of one copper shape: four ages, each with and without wax. */
public final class CopperFamily {
    private final List<Supplier<Block>> aging = new ArrayList<>();
    private final List<Supplier<Block>> waxed = new ArrayList<>();

    /** Uses the block of the game as the youngest one if there is one, and adds the seven others. */
    CopperFamily(String name, Supplier<Block> existing, Function<WeatherState, BlockBehaviour.Properties> properties, BiFunction<WeatherState, BlockBehaviour.Properties, Block> agingBlock,
                 BiFunction<WeatherState, BlockBehaviour.Properties, Block> waxedBlock, BiFunction<Block, Item.Properties, Item> item) {
        for (WeatherState age : WeatherState.values()) {
            String full = (age == WeatherState.UNAFFECTED ? "" : age.name().toLowerCase(java.util.Locale.ROOT) + "_") + name;
            this.aging.add(age == WeatherState.UNAFFECTED && existing != null ? existing : register(full, () -> agingBlock.apply(age, properties.apply(age)), item));
            this.waxed.add(register("waxed_" + full, () -> waxedBlock.apply(age, properties.apply(age)), item));
        }
    }

    CopperFamily(String name, Function<WeatherState, BlockBehaviour.Properties> properties, BiFunction<WeatherState, BlockBehaviour.Properties, Block> agingBlock,
                 Function<BlockBehaviour.Properties, Block> waxedBlock) {
        this(name, null, properties, agingBlock, (age, made) -> waxedBlock.apply(made), BlockItem::new);
    }

    private static Supplier<Block> register(String name, Supplier<Block> made, BiFunction<Block, Item.Properties, Item> item) {
        Supplier<Block> block = ModBlocks.BLOCKS.register(name, made);
        ModItems.ITEMS.register(name, () -> item.apply(block.get(), new Item.Properties()));
        return block;
    }

    static MaterialColor colorOf(WeatherState age) {
        return switch (age) {
            case UNAFFECTED -> Blocks.COPPER_BLOCK.defaultMaterialColor();
            case EXPOSED -> MaterialColor.TERRACOTTA_LIGHT_GRAY;
            case WEATHERED -> MaterialColor.WARPED_STEM;
            case OXIDIZED -> MaterialColor.WARPED_NYLIUM;
        };
    }

    public Block aging(WeatherState age) {
        return this.aging.get(age.ordinal()).get();
    }

    public Block waxed(WeatherState age) {
        return this.waxed.get(age.ordinal()).get();
    }

    /** Without wax first, from the youngest to the oldest. */
    public List<Block> all() {
        List<Block> blocks = new ArrayList<>();
        this.aging.forEach(block -> blocks.add(block.get()));
        this.waxed.forEach(block -> blocks.add(block.get()));
        return blocks;
    }

    void link() {
        CopperWeatheringHelper.registerOxidationChain(this.aging.get(0), this.aging.get(1), this.aging.get(2), this.aging.get(3));
        for (int i = 0; i < this.aging.size(); i++) {
            CopperWeatheringHelper.registerWaxable(this.aging.get(i), this.waxed.get(i));
        }
    }
}
