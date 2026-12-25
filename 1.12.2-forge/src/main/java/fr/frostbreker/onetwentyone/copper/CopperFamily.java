package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.common.block.LaterItemBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/** The eight blocks of one copper shape: four ages, each with and without wax. */
public final class CopperFamily {
    private final List<Supplier<Block>> aging = new ArrayList<>();
    private final List<Supplier<Block>> waxed = new ArrayList<>();

    /** Uses the block of another mod as the youngest one if it is given, and adds the seven others. */
    public CopperFamily(String name, @Nullable Supplier<Block> existing, Function<WeatherState, Props> properties, BiFunction<WeatherState, Props, Block> agingBlock,
                 BiFunction<WeatherState, Props, Block> waxedBlock, Function<Block, Item> item) {
        for (WeatherState age : WeatherState.values()) {
            String full = (age == WeatherState.UNAFFECTED ? "" : age.name().toLowerCase(Locale.ROOT) + "_") + name;
            this.aging.add(age == WeatherState.UNAFFECTED && existing != null ? existing : register(full, () -> agingBlock.apply(age, properties.apply(age)), item));
            this.waxed.add(register("waxed_" + full, () -> waxedBlock.apply(age, properties.apply(age)), item));
        }
    }

    public CopperFamily(String name, Function<WeatherState, Props> properties, BiFunction<WeatherState, Props, Block> agingBlock, Function<Props, Block> waxedBlock) {
        this(name, null, properties, agingBlock, (age, made) -> waxedBlock.apply(made), LaterItemBlock::new);
    }

    private static Supplier<Block> register(String name, Supplier<Block> made, Function<Block, Item> item) {
        Supplier<Block> block = ModBlocks.BLOCKS.register(name, made);
        ModItems.ITEMS.register(name, () -> item.apply(block.get()));
        return block;
    }

    public static MapColor colorOf(WeatherState age) {
        return switch (age) {
            case UNAFFECTED -> MapColor.ADOBE;
            case EXPOSED -> MapColor.SILVER_STAINED_HARDENED_CLAY;
            case WEATHERED, OXIDIZED -> MapColor.CYAN;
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

    public void link() {
        for (int i = 0; i < this.aging.size(); i++) {
            Block block = this.aging.get(i).get();
            // The youngest one is absent when the other mod is.
            if (block != Blocks.AIR) {
                CopperWeatheringHelper.registerWaxable(this.aging.get(i), this.waxed.get(i));
                if (i + 1 < this.aging.size()) {
                    CopperWeatheringHelper.registerNext(block, this.aging.get(i + 1).get());
                }
            }
        }
    }
}
